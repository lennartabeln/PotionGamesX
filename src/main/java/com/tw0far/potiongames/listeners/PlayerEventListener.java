package com.tw0far.potiongames.listeners;

import com.tw0far.potiongames.PotionGamesX;
import com.tw0far.potiongames.models.Messages;
import com.tw0far.potiongames.util.PluginVersion;
import com.tw0far.potiongames.util.UpdateChecker;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;


/**
 * Handles player-specific events (join, quit, move).
 * Extracted from monolithic Events.java.
 */
public class PlayerEventListener implements Listener {
    private final PotionGamesX plugin;

    public PlayerEventListener(PotionGamesX plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        // DB write runs off the join thread
        org.bukkit.Bukkit.getAsyncScheduler().runNow(plugin, task ->
            plugin.getDatabaseManager().createPlayer(p.getUniqueId().toString()));
        // Legacy gated the update notice with pg.update; keep accepting it.
        if (p.hasPermission("pg.version") || p.hasPermission("pg.update")) {
            notifyUpdate(p);
        }

        // Auto-join first lobby if configured
        if (plugin.getConfigManager().isGameServer() || plugin.getConfigManager().isStartOnJoin()) {
            plugin.getGame().autoJoinLobby(p);
        }
        // Legacy hid the join message of a player who lands straight in a game
        // server lobby (`e.joinMessage(null)`).
        if (plugin.getConfigManager().isGameServer() && plugin.getGame().isInLobby(p)) {
            e.joinMessage(null);
        }
    }

    /**
     * Tells an admin with {@code pg.version} (or the legacy {@code pg.update}) that
     * a newer release exists: the version line, the clickable direct download link
     * and the hint to {@code /pg version download}. The result is cached by
     * {@link UpdateChecker} for a few minutes, so joins do not query GitHub each time.
     */
    private void notifyUpdate(Player p) {
        new UpdateChecker(plugin).getRelease(release -> {
            if (release == null) {
                return;
            }
            String current = plugin.getPluginMeta().getVersion();
            if (!PluginVersion.isNewer(release.tag(), current)) {
                return;
            }
            p.getScheduler().run(plugin, task -> {
                p.sendMessage(Messages.UpdateAvailable(current, release.tag()));
                if (release.downloadUrl() != null) {
                    p.sendMessage(Messages.UpdateLink(release.downloadUrl()));
                    p.sendMessage(Messages.UpdateDownloadHint());
                }
            }, null);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        String lobbyId = null;
        if (plugin.getGame().isInLobby(p)) {
            lobbyId = plugin.getGame().getPlayerLobby(p);
        } else if (plugin.getGame().isSpectatingInLobby(p)) {
            lobbyId = plugin.getGame().getSpectatorLobby(p);
        }
        if (lobbyId != null) {
            plugin.onLeaveLobby(p, lobbyId);
            e.quitMessage(null);
        }
    }
}
