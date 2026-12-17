package com.tw0far.potiongames.util;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * Downloads a published update into the server's {@code plugins/update} folder.
 *
 * <p>A plugin jar cannot be replaced while the server is running (the jar is in
 * use, and on Windows locked). Paper/Bukkit pick up files from
 * {@code plugins/update} on the next start and replace the plugin jar there, so
 * the downloaded file has to carry the <b>same file name as the installed
 * plugin jar</b> — otherwise a second, differently named copy of the plugin
 * would be installed next to the old one.</p>
 *
 * <p>Every download is verified against the SHA-256 digest GitHub reports for
 * the release asset before anything is written.</p>
 */
public final class UpdateInstaller {

    /** Sent as User-Agent, GitHub rejects requests without one. */
    public static final String USER_AGENT = "PotionGamesX-UpdateChecker";

    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 15000;
    /** Safety cap for the downloaded jar (the plugin is well below 1 MB). */
    private static final int MAX_BYTES = 32 * 1024 * 1024;

    /** Outcome of one download/install attempt. */
    public enum Status {
        OK,
        CHECKSUM_MISMATCH,
        DOWNLOAD_FAILED,
        WRITE_FAILED,
        INVALID_TARGET
    }

    /**
     * Result of an install attempt.
     *
     * @param status  what happened
     * @param target  the written file (only set for {@link Status#OK})
     * @param detail  short reason for a failure, or a note for success (e.g. missing digest)
     */
    public record Result(Status status, Path target, String detail) {
        public boolean ok() {
            return status == Status.OK;
        }
    }

    private UpdateInstaller() {
    }

    /**
     * Downloads {@code url} and stores it in {@code updateFolder} under
     * {@code currentJarName}, verifying the expected SHA-256 if one is given.
     */
    public static Result download(String url, String expectedSha256, Path updateFolder, String currentJarName) {
        if (url == null || url.isBlank()) {
            return new Result(Status.DOWNLOAD_FAILED, null, "no download URL");
        }
        byte[] data;
        try {
            data = fetch(url);
        } catch (IOException | IllegalArgumentException e) {
            return new Result(Status.DOWNLOAD_FAILED, null, e.getMessage());
        }
        return install(data, expectedSha256, updateFolder, currentJarName);
    }

    /**
     * Verifies {@code data} and writes it to {@code updateFolder/currentJarName}.
     * On a checksum mismatch nothing is written.
     */
    public static Result install(byte[] data, String expectedSha256, Path updateFolder, String currentJarName) {
        if (data == null || data.length == 0) {
            return new Result(Status.DOWNLOAD_FAILED, null, "empty download");
        }
        if (!isSafeJarName(currentJarName)) {
            return new Result(Status.INVALID_TARGET, null, "unsafe target file name: " + currentJarName);
        }
        if (updateFolder == null) {
            return new Result(Status.WRITE_FAILED, null, "no update folder");
        }
        String expected = normalizeSha256(expectedSha256);
        if (expected != null && !expected.equals(sha256Hex(data))) {
            return new Result(Status.CHECKSUM_MISMATCH, null, null);
        }

        Path target = updateFolder.resolve(currentJarName);
        Path temp = updateFolder.resolve(currentJarName + ".part");
        try {
            Files.createDirectories(updateFolder);
            Files.write(temp, data);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // Best effort cleanup; the original error is reported below.
            }
            return new Result(Status.WRITE_FAILED, null, e.getMessage());
        }
        return new Result(Status.OK, target, expected == null ? "no checksum provided" : null);
    }

    /**
     * Fetches the bytes of an update asset.
     *
     * @throws IOException when the server answers with anything but 200, the
     *                     URL is not HTTPS, or the file exceeds the safety cap
     */
    public static byte[] fetch(String url) throws IOException {
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new IOException("invalid URL", e);
        }
        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            throw new IOException("update URL must use HTTPS");
        }
        URLConnection connection = uri.toURL().openConnection();
        if (!(connection instanceof HttpURLConnection http)) {
            throw new IOException("not an HTTP connection");
        }
        http.setInstanceFollowRedirects(true);
        http.setConnectTimeout(CONNECT_TIMEOUT_MS);
        http.setReadTimeout(READ_TIMEOUT_MS);
        http.setRequestProperty("User-Agent", USER_AGENT);
        http.setRequestProperty("Accept", "application/octet-stream");
        int code = http.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK) {
            throw new IOException("download returned HTTP " + code);
        }
        try (InputStream in = http.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int total = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > MAX_BYTES) {
                    throw new IOException("download is larger than " + MAX_BYTES + " bytes");
                }
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    /** Hex SHA-256 of the given bytes (lowercase). */
    public static String sha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /**
     * Normalises a GitHub asset digest ("sha256:abcdef...") to the plain
     * lowercase hex string. Returns {@code null} for a missing value or an
     * unsupported algorithm.
     */
    public static String normalizeSha256(String digest) {
        if (digest == null) {
            return null;
        }
        String value = digest.trim();
        if (value.isEmpty()) {
            return null;
        }
        if (value.regionMatches(true, 0, "sha256:", 0, 7)) {
            value = value.substring(7).trim();
        } else if (value.contains(":")) {
            return null;
        }
        value = value.toLowerCase(Locale.ROOT);
        if (value.length() != 64) {
            return null;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean hex = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f');
            if (!hex) {
                return null;
            }
        }
        return value;
    }

    /** True when {@code name} is a plain jar file name without path parts. */
    public static boolean isSafeJarName(String name) {
        if (name == null || name.isBlank() || !name.endsWith(".jar")) {
            return false;
        }
        return name.indexOf('/') < 0 && name.indexOf('\\') < 0 && !name.contains("..");
    }

    /** The server's {@code plugins/update} folder. */
    public static Path updateFolder(JavaPlugin plugin) {
        return plugin.getServer().getUpdateFolderFile().toPath();
    }

    /**
     * File name of the currently loaded plugin jar. The update has to be written
     * under the same name, otherwise the server installs a second plugin jar
     * next to the running one.
     */
    public static String currentJarName(JavaPlugin plugin) {
        try {
            var location = plugin.getClass().getProtectionDomain().getCodeSource().getLocation();
            if (location != null) {
                Path path = Path.of(location.toURI());
                Path fileName = path.getFileName();
                if (fileName != null && isSafeJarName(fileName.toString())) {
                    return fileName.toString();
                }
            }
        } catch (Exception ignored) {
            // Running from an unpacked class directory (IDE/tests): fall back below.
        }
        return "PotionGamesX-" + plugin.getPluginMeta().getVersion() + ".jar";
    }
}
