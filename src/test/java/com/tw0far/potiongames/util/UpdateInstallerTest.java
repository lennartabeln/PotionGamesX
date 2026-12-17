package com.tw0far.potiongames.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checksum verification and the plugins/update target handling. */
class UpdateInstallerTest {

    /** SHA-256 of the ASCII string "abc". */
    private static final String ABC_SHA256 =
        "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

    private static final byte[] DATA = "abc".getBytes(StandardCharsets.UTF_8);

    @TempDir
    Path updateFolder;

    @Test
    void sha256HexMatchesKnownVector() {
        assertEquals(ABC_SHA256, UpdateInstaller.sha256Hex(DATA));
    }

    @Test
    void digestPrefixIsNormalised() {
        assertEquals(ABC_SHA256, UpdateInstaller.normalizeSha256("sha256:" + ABC_SHA256.toUpperCase()));
        assertEquals(ABC_SHA256, UpdateInstaller.normalizeSha256(ABC_SHA256));
        assertNull(UpdateInstaller.normalizeSha256(null));
        assertNull(UpdateInstaller.normalizeSha256(" "));
        assertNull(UpdateInstaller.normalizeSha256("sha256:too-short"));
        assertNull(UpdateInstaller.normalizeSha256("sha512:" + "a".repeat(128)));
        assertNull(UpdateInstaller.normalizeSha256("sha256:" + "z".repeat(64)));
    }

    @Test
    void installsVerifiedJarUnderTheCurrentFileName() throws IOException {
        UpdateInstaller.Result result = UpdateInstaller.install(
            DATA, "sha256:" + ABC_SHA256, updateFolder, "PotionGamesX-1.0.1.jar");

        assertTrue(result.ok());
        assertEquals(updateFolder.resolve("PotionGamesX-1.0.1.jar"), result.target());
        assertEquals("abc", Files.readString(result.target()));
        // the temporary .part file must not stay behind
        assertFalse(Files.exists(updateFolder.resolve("PotionGamesX-1.0.1.jar.part")));
    }

    @Test
    void installsWithoutDigestButReportsIt() throws IOException {
        UpdateInstaller.Result result = UpdateInstaller.install(
            DATA, null, updateFolder, "PotionGamesX-1.0.1.jar");

        assertTrue(result.ok());
        assertEquals("no checksum provided", result.detail());
        assertTrue(Files.exists(updateFolder.resolve("PotionGamesX-1.0.1.jar")));
    }

    @Test
    void mismatchWritesNothing() {
        UpdateInstaller.Result result = UpdateInstaller.install(
            DATA, "0".repeat(64), updateFolder, "PotionGamesX-1.0.1.jar");

        assertEquals(UpdateInstaller.Status.CHECKSUM_MISMATCH, result.status());
        assertNull(result.target());
        assertFalse(Files.exists(updateFolder.resolve("PotionGamesX-1.0.1.jar")));
        assertFalse(Files.exists(updateFolder.resolve("PotionGamesX-1.0.1.jar.part")));
    }

    @Test
    void unsafeFileNamesAreRejected() {
        for (String name : new String[]{"../escape.jar", "sub/dir.jar", "sub\\dir.jar", "..", "", "no-extension"}) {
            UpdateInstaller.Result result = UpdateInstaller.install(DATA, ABC_SHA256, updateFolder, name);
            assertEquals(UpdateInstaller.Status.INVALID_TARGET, result.status(), "name: " + name);
        }
    }

    @Test
    void emptyDownloadIsRejected() {
        UpdateInstaller.Result result = UpdateInstaller.install(
            new byte[0], ABC_SHA256, updateFolder, "PotionGamesX-1.0.1.jar");
        assertEquals(UpdateInstaller.Status.DOWNLOAD_FAILED, result.status());
    }

    @Test
    void downloadWithoutUrlFailsCleanly() {
        UpdateInstaller.Result result = UpdateInstaller.download(
            null, ABC_SHA256, updateFolder, "PotionGamesX-1.0.1.jar");
        assertEquals(UpdateInstaller.Status.DOWNLOAD_FAILED, result.status());
    }

    @Test
    void nonHttpsUrlsAreRefused() {
        UpdateInstaller.Result result = UpdateInstaller.download(
            "http://example.invalid/update.jar", ABC_SHA256, updateFolder, "PotionGamesX-1.0.1.jar");
        assertEquals(UpdateInstaller.Status.DOWNLOAD_FAILED, result.status());
        assertTrue(result.detail().contains("HTTPS"));
    }
}
