package com.tw0far.potiongames.docs;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The legacy update node is gone: /pg version and the join notice use pg.version only. */
class PluginPermissionsTest {

    @Test
    void pluginYmlDeclaresVersionWithoutTheLegacyNode() throws Exception {
        String pluginYml = Files.readString(Path.of("src", "main", "resources", "plugin.yml"), StandardCharsets.UTF_8);

        assertTrue(pluginYml.contains("pg.version:"), "pg.version must be declared");
        assertFalse(pluginYml.contains("pg.update:"), "pg.update must not be declared anymore");
    }

    @Test
    void documentationDoesNotMentionTheRemovedNode() throws Exception {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        String store = Files.readString(Path.of("docs", "store", "spigot-description.txt"), StandardCharsets.UTF_8);

        assertFalse(readme.contains("pg.update"), "README still mentions pg.update");
        assertFalse(store.contains("pg.update"), "store description still mentions pg.update");
    }
}
