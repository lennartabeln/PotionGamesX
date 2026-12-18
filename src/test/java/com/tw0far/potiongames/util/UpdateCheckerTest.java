package com.tw0far.potiongames.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/** The release list is parsed with a linear scan, no backtracking regex. */
class UpdateCheckerTest {

    private static String release(String tag, boolean draft) {
        return """
            {
              "url": "https://api.github.com/repos/x/y/releases/1",
              "assets_url": "https://api.github.com/repos/x/y/releases/1/assets",
              "tag_name": "%s",
              "target_commitish": "main",
              "name": "PotionGamesX-%s",
              "draft": %s,
              "prerelease": true,
              "created_at": "2026-11-13T21:08:14Z"
            }""".formatted(tag, tag, draft);
    }

    private static String body(String... releases) {
        return "[" + String.join(",", releases) + "]";
    }

    @Test
    void picksTheHighestVersionNotTheFirstEntry() {
        String json = body(
            release("1.0.0-dev.3", false),
            release("1.0.0-dev.20", false),
            release("1.0.0-dev.9", false));
        assertEquals("1.0.0-dev.20", UpdateChecker.newestTagIn(json));
    }

    @Test
    void aDevelopmentBuildAlsoSeesTheStableRelease() {
        String json = body(
            release("1.0.0-dev.60", false),
            release("1.0.0", false));
        assertEquals("1.0.0", UpdateChecker.newestTagIn(json, true));
    }

    @Test
    void aStableInstallIgnoresDevelopmentBuilds() {
        String json = body(
            release("0.9.0", false),
            release("1.0.0-dev.60", false));
        assertEquals("0.9.0", UpdateChecker.newestTagIn(json, false));
    }

    @Test
    void aStableInstallWithoutAnyStableReleaseSeesNothing() {
        String json = body(release("1.0.0-dev.60", false));
        assertNull(UpdateChecker.newestTagIn(json, false));
    }

    @Test
    void preReleaseDetectionUsesTheQualifier() {
        org.junit.jupiter.api.Assertions.assertTrue(PluginVersion.isPreRelease("1.0.0-dev.60"));
        org.junit.jupiter.api.Assertions.assertFalse(PluginVersion.isPreRelease("1.0.0"));
        org.junit.jupiter.api.Assertions.assertFalse(PluginVersion.isPreRelease(null));
    }

    @Test
    void skipsDraftReleases() {
        String json = body(
            release("1.0.0-dev.20", false),
            release("1.0.0-dev.21", true));
        assertEquals("1.0.0-dev.20", UpdateChecker.newestTagIn(json));
    }

    @Test
    void draftAsFirstEntryIsStillSkipped() {
        String json = body(release("2.0.0", true), release("1.0.0-dev.25", false));
        assertEquals("1.0.0-dev.25", UpdateChecker.newestTagIn(json));
    }

    @Test
    void emptyListHasNoVersion() {
        assertNull(UpdateChecker.newestTagIn("[]"));
        assertNull(UpdateChecker.newestTagIn(""));
    }

    @Test
    void garbageDoesNotThrow() {
        assertNull(UpdateChecker.newestTagIn("{\"message\":\"Not Found\"}"));
        assertNull(UpdateChecker.newestTagIn("\"tag_name\" ".repeat(10_000)));
    }

    private static String releaseWithAsset(String tag, boolean draft, String assetName, String digest, String url) {
        return """
            {
              "tag_name": "%s",
              "draft": %s,
              "assets": [
                {
                  "name": "%s",
                  "size": 323391,
                  "digest": %s,
                  "browser_download_url": "%s"
                }
              ]
            }""".formatted(tag, draft, assetName,
                digest == null ? "null" : "\"" + digest + "\"", url);
    }

    @Test
    void newestReleaseCarriesAssetUrlAndSha256() {
        String json = body(
            releaseWithAsset("1.0.1", false, "PotionGamesX-1.0.1.jar",
                "sha256:422a6fa6db1766474cf560f0cd5abece130d229e489448fd44f9f4fa746c1217",
                "https://github.com/lennartabeln/PotionGamesX/releases/download/1.0.1/PotionGamesX-1.0.1.jar"),
            releaseWithAsset("1.0.2", false, "PotionGamesX-1.0.2.jar",
                "sha256:aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                "https://github.com/lennartabeln/PotionGamesX/releases/download/1.0.2/PotionGamesX-1.0.2.jar"));

        UpdateChecker.Release release = UpdateChecker.newestReleaseIn(json, true);

        assertEquals("1.0.2", release.tag());
        assertEquals("https://github.com/lennartabeln/PotionGamesX/releases/download/1.0.2/PotionGamesX-1.0.2.jar",
            release.downloadUrl());
        assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", release.sha256());
    }

    @Test
    void stableInstallSkipsDevelopmentReleaseAsset() {
        String json = body(
            releaseWithAsset("1.0.1", false, "PotionGamesX-1.0.1.jar",
                "sha256:bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
                "https://example.invalid/1.0.1.jar"),
            releaseWithAsset("1.0.2-dev.1", false, "PotionGamesX-1.0.2-dev.1.jar",
                "sha256:cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc",
                "https://example.invalid/1.0.2-dev.1.jar"));

        UpdateChecker.Release release = UpdateChecker.newestReleaseIn(json, false);

        assertEquals("1.0.1", release.tag());
        assertEquals("https://example.invalid/1.0.1.jar", release.downloadUrl());
    }

    @Test
    void missingDigestAndForeignAssetYieldNoDownloadData() {
        String noDigest = body(releaseWithAsset("1.0.1", false, "PotionGamesX-1.0.1.jar", null,
            "https://example.invalid/1.0.1.jar"));
        UpdateChecker.Release release = UpdateChecker.newestReleaseIn(noDigest, true);
        assertEquals("1.0.1", release.tag());
        assertNull(release.sha256());
        assertEquals("https://example.invalid/1.0.1.jar", release.downloadUrl());

        String foreignAsset = body(releaseWithAsset("1.0.1", false, "something-else.jar",
            "sha256:dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd",
            "https://example.invalid/other.jar"));
        UpdateChecker.Release other = UpdateChecker.newestReleaseIn(foreignAsset, true);
        assertEquals("1.0.1", other.tag());
        assertNull(other.downloadUrl());
        assertNull(other.sha256());
    }

    @Test
    void unsupportedDigestAlgorithmIsIgnored() {
        String json = body(releaseWithAsset("1.0.1", false, "PotionGamesX-1.0.1.jar",
            "sha512:" + "e".repeat(128), "https://example.invalid/1.0.1.jar"));
        assertNull(UpdateChecker.newestReleaseIn(json, true).sha256());
    }

    @Test
    void noReleaseAtAllIsNull() {
        assertNull(UpdateChecker.newestReleaseIn("[]", true));
    }

    @Test
    void cachedReleaseIsReusedUntilItExpires() {
        UpdateChecker.clearCache();
        String repo = "example/repo";
        UpdateChecker.Release release =
            new UpdateChecker.Release("1.0.2", "https://example.invalid/PotionGamesX-1.0.2.jar", "ab".repeat(32));

        assertNull(UpdateChecker.cachedRelease(repo, false, 1_000L));
        UpdateChecker.cacheRelease(repo, false, release, 1_000L);

        assertSame(release, UpdateChecker.cachedRelease(repo, false, 1_000L + 5 * 60_000L));
        assertNull(UpdateChecker.cachedRelease(repo, false, 1_000L + UpdateChecker.CACHE_MILLIS + 1));
        // the development channel has its own entry
        assertNull(UpdateChecker.cachedRelease(repo, true, 2_000L));
        UpdateChecker.clearCache();
    }

    @Test
    void failedLookupIsNotCached() {
        UpdateChecker.clearCache();
        String repo = "example/other";
        UpdateChecker.cacheRelease(repo, false, null, 1_000L);

        assertNull(UpdateChecker.cachedRelease(repo, false, 1_000L));
        UpdateChecker.clearCache();
    }
}
