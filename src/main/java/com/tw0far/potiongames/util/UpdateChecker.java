package com.tw0far.potiongames.util;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;

/**
 * Looks up the newest published version of the plugin.
 *
 * <p>Versions come from the GitHub releases of the project. The legacy SpigotMC
 * resource is not used any more: it still carries the old {@code 7.x} line, so
 * every 1.x install was told to "update" to an older build.</p>
 *
 * <p>Two channels: a development build ({@code 1.0.0-dev.N}) is told about newer
 * development builds and about the stable release, a stable build only about newer
 * stable releases.</p>
 */
public record UpdateChecker(JavaPlugin plugin, String repository) {

    /** Repository that hosts the releases. */
    public static final String DEFAULT_REPOSITORY = "lennartabeln/PotionGamesX";

    private static final String TAG_KEY = "\"tag_name\"";
    private static final String DRAFT_KEY = "\"draft\"";
    private static final String ASSET_URL_KEY = "\"browser_download_url\"";
    private static final String ASSET_DIGEST_KEY = "\"digest\"";

    /**
     * How long a successful lookup is reused. Joins (pg.version / pg.update) and
     * /pg version calls then do not send a GitHub request every time, which keeps
     * the plugin far away from GitHub's unauthenticated rate limit.
     */
    static final long CACHE_MILLIS = 10 * 60 * 1000L;

    private record CachedRelease(Release release, long fetchedAt) {
    }

    private static final Map<String, CachedRelease> CACHE = new ConcurrentHashMap<>();

    /**
     * One published release with the jar asset the updater can download.
     *
     * @param tag         release tag, e.g. {@code 1.0.2} or {@code 1.0.2-dev.1}
     * @param downloadUrl direct asset URL ({@code null} when the release has no jar asset)
     * @param sha256      lowercase hex SHA-256 of the asset ({@code null} when GitHub did not report one)
     */
    public record Release(String tag, String downloadUrl, String sha256) {
    }

    public UpdateChecker(JavaPlugin plugin) {
        this(plugin, DEFAULT_REPOSITORY);
    }

    /**
     * Fetches the newest version asynchronously. The consumer is always invoked:
     * with the newest version on success, or with null when the lookup fails.
     */
    public void getVersion(final Consumer<String> consumer) {
        getRelease(release -> consumer.accept(release == null ? null : release.tag()));
    }

    /**
     * Fetches the newest release (tag, asset URL, SHA-256) asynchronously. The
     * consumer is always invoked: with the newest release on success, or with
     * null when the lookup fails.
     */
    public void getRelease(final Consumer<Release> consumer) {
        // A development build watches both channels, so it hears about the next dev
        // build and about the stable release that ends the line. A stable install only
        // watches stable releases and is never pointed at a dev build.
        boolean includePreReleases = PluginVersion.isPreRelease(
            plugin.getPluginMeta().getVersion());
        Release cached = cachedRelease(repository, includePreReleases, System.currentTimeMillis());
        if (cached != null) {
            Bukkit.getAsyncScheduler().runNow(plugin, scheduledTask -> consumer.accept(cached));
            return;
        }
        String url = "https://api.github.com/repos/" + repository + "/releases?per_page=50";
        Bukkit.getAsyncScheduler().runNow(plugin, scheduledTask -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URI(url).toURL().openConnection();
                connection.setRequestProperty("Accept", "application/vnd.github+json");
                connection.setRequestProperty("User-Agent", UpdateInstaller.USER_AGENT);
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    consumer.accept(null);
                    return;
                }
                String body;
                try (InputStream inputStream = connection.getInputStream();
                     Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8)) {
                    body = scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
                }
                Release release = newestReleaseIn(body, includePreReleases);
                cacheRelease(repository, includePreReleases, release, System.currentTimeMillis());
                consumer.accept(release);
            } catch (IOException | URISyntaxException e) {
                plugin.getLogger().log(Level.INFO, "Cannot look for updates: " + e.getMessage());
                consumer.accept(null);
            }
        });
    }

    /** Cached release for a channel, or {@code null} when missing or older than the TTL. */
    static Release cachedRelease(String repository, boolean includePreReleases, long nowMillis) {
        CachedRelease cached = CACHE.get(cacheKey(repository, includePreReleases));
        if (cached == null || nowMillis - cached.fetchedAt() > CACHE_MILLIS) {
            return null;
        }
        return cached.release();
    }

    /** Stores a successful lookup; {@code null} (failed lookup) is never cached. */
    static void cacheRelease(String repository, boolean includePreReleases, Release release, long nowMillis) {
        if (release == null) {
            return;
        }
        CACHE.put(cacheKey(repository, includePreReleases), new CachedRelease(release, nowMillis));
    }

    static void clearCache() {
        CACHE.clear();
    }

    private static String cacheKey(String repository, boolean includePreReleases) {
        return repository + '|' + includePreReleases;
    }

    /**
     * Downloads {@code release} into {@code plugins/update} on the async scheduler
     * and hands the result to the consumer. The server installs the file on the
     * next restart.
     */
    public void download(Release release, final Consumer<UpdateInstaller.Result> consumer) {
        if (release == null) {
            consumer.accept(new UpdateInstaller.Result(UpdateInstaller.Status.DOWNLOAD_FAILED, null, "no release"));
            return;
        }
        Bukkit.getAsyncScheduler().runNow(plugin, scheduledTask -> consumer.accept(UpdateInstaller.download(
            release.downloadUrl(),
            release.sha256(),
            UpdateInstaller.updateFolder(plugin),
            UpdateInstaller.currentJarName(plugin))));
    }

    /**
     * Newest non-draft tag in a GitHub releases response.
     *
     * <p>Plain index scan instead of a regular expression: the response is
     * attacker-influenced data and a backtracking pattern over it is a
     * denial-of-service risk (CodeQL {@code java/polynomial-redos}).</p>
     */
    static String newestTagIn(String body) {
        return newestTagIn(body, true);
    }

    /** Newest release (including pre-releases) with its asset URL and digest. */
    static Release newestReleaseIn(String body) {
        return newestReleaseIn(body, true);
    }

    /**
     * Newest release with its asset URL and SHA-256 digest.
     *
     * @param includePreReleases false to ignore {@code -dev.N} style tags, which is what a
     *                           stable install must do
     */
    static Release newestReleaseIn(String body, boolean includePreReleases) {
        String tag = null;
        int start = -1;
        int limit = -1;
        int cursor = 0;
        while (cursor < body.length()) {
            int tagKey = body.indexOf(TAG_KEY, cursor);
            if (tagKey < 0) {
                break;
            }
            int nextTagKey = body.indexOf(TAG_KEY, tagKey + TAG_KEY.length());
            int blockLimit = nextTagKey < 0 ? body.length() : nextTagKey;
            String candidate = quotedValueAfter(body, tagKey + TAG_KEY.length(), blockLimit);
            if (candidate != null && !isDraft(body, tagKey, blockLimit)
                && (includePreReleases || !PluginVersion.isPreRelease(candidate))
                && (tag == null || PluginVersion.isNewer(candidate, tag))) {
                tag = candidate;
                start = tagKey;
                limit = blockLimit;
            }
            cursor = blockLimit;
        }
        if (tag == null) {
            return null;
        }
        return releaseAsset(body, tag, start, limit);
    }

    /**
     * Finds the jar asset of a release: the asset named {@code PotionGamesX-<tag>.jar}
     * (that is what the release workflow uploads) and its direct URL plus digest.
     */
    private static Release releaseAsset(String body, String tag, int start, int limit) {
        String assetName = "PotionGamesX-" + tag + ".jar";
        int asset = body.indexOf("\"name\": \"" + assetName + "\"", start);
        if (asset < 0) {
            // GitHub can include spaces after the colon.
            asset = body.indexOf("\"" + assetName + "\"", start);
        }
        if (asset < 0 || asset >= limit) {
            return new Release(tag, null, null);
        }
        String url = stringValueAfterKey(body, ASSET_URL_KEY, asset, limit);
        String digest = stringValueAfterKey(body, ASSET_DIGEST_KEY, asset, limit);
        return new Release(tag, url, UpdateInstaller.normalizeSha256(digest));
    }

    /** Reads the string literal that follows a JSON key, ignoring {@code null} values. */
    private static String stringValueAfterKey(String body, String key, int from, int limit) {
        int keyIndex = body.indexOf(key, from);
        if (keyIndex < 0 || keyIndex >= limit) {
            return null;
        }
        int colon = body.indexOf(':', keyIndex + key.length());
        if (colon < 0 || colon >= limit) {
            return null;
        }
        int i = colon + 1;
        while (i < limit && Character.isWhitespace(body.charAt(i))) {
            i++;
        }
        if (i >= limit || body.charAt(i) != '"') {
            return null;
        }
        int close = body.indexOf('"', i + 1);
        if (close < 0 || close > limit) {
            return null;
        }
        return body.substring(i + 1, close).trim();
    }

    /**
     * Newest non-draft tag in a GitHub releases response.
     *
     * @param includePreReleases false to ignore {@code -dev.N} style tags, which is what a
     *                           stable install must do
     */
    static String newestTagIn(String body, boolean includePreReleases) {
        String newest = null;
        int cursor = 0;
        while (cursor < body.length()) {
            int tagKey = body.indexOf(TAG_KEY, cursor);
            if (tagKey < 0) {
                break;
            }
            int nextTagKey = body.indexOf(TAG_KEY, tagKey + TAG_KEY.length());
            int limit = nextTagKey < 0 ? body.length() : nextTagKey;

            String tag = quotedValueAfter(body, tagKey + TAG_KEY.length(), limit);
            if (tag != null && !isDraft(body, tagKey, limit)
                && (includePreReleases || !PluginVersion.isPreRelease(tag))
                && (newest == null || PluginVersion.isNewer(tag, newest))) {
                newest = tag;
            }
            cursor = limit;
        }
        return newest;
    }

    /** Reads the string literal that follows a JSON key's colon. */
    private static String quotedValueAfter(String body, int from, int limit) {
        int colon = body.indexOf(':', from);
        if (colon < 0 || colon >= limit) {
            return null;
        }
        int open = body.indexOf('"', colon + 1);
        if (open < 0 || open >= limit) {
            return null;
        }
        int close = body.indexOf('"', open + 1);
        if (close < 0 || close > limit) {
            return null;
        }
        return body.substring(open + 1, close).trim();
    }

    /** Draft flag of the release object that starts at {@code from}. */
    private static boolean isDraft(String body, int from, int limit) {
        int key = body.indexOf(DRAFT_KEY, from);
        if (key < 0 || key >= limit) {
            return false;
        }
        int colon = body.indexOf(':', key);
        if (colon < 0 || colon >= limit) {
            return false;
        }
        for (int i = colon + 1; i < limit; i++) {
            char c = body.charAt(i);
            if (c == 't') {
                return true;
            }
            if (c == 'f') {
                return false;
            }
        }
        return false;
    }
}
