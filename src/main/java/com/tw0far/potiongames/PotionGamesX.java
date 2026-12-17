package com.tw0far.potiongames;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import com.tw0far.potiongames.bootstrap.BootstrapInitializer;
import com.tw0far.potiongames.bootstrap.ChestLootInitializer;
import com.tw0far.potiongames.bootstrap.EnableBootstrapInitializer;
import com.tw0far.potiongames.commands.CommandDispatcher;
import com.tw0far.potiongames.handlers.JoinLobbyHandler;
import com.tw0far.potiongames.handlers.ISetupHandler;
import com.tw0far.potiongames.handlers.SetupHandler;
import com.tw0far.potiongames.listeners.*;
import com.tw0far.potiongames.managers.*;
import com.tw0far.potiongames.models.Game;
import com.tw0far.potiongames.models.Lobby;
import com.tw0far.potiongames.models.Messages;
import com.tw0far.potiongames.util.BungeeConnector;
import com.tw0far.potiongames.util.PluginVersion;
import com.tw0far.potiongames.util.UpdateChecker;
import com.tw0far.potiongames.util.UpdateInstaller;

import java.util.logging.Level;
import java.util.logging.Logger;

public class PotionGamesX extends JavaPlugin {

    private static PotionGamesX instance;
    private final Game game = new Game();
    private IConfigurationManager configManager;
    private ILobbyStateManager lobbyStateManager;
    private IArenaStateManager arenaStateManager;
    private IItemStateManager itemStateManager;
    private ISetupStateManager setupStateManager;
    private IDatabaseManager databaseManager;
    private ISetupHandler setupHandler;
    private JoinLobbyHandler joinLobbyHandler;
    private PlayerScoreboardManager scoreboardManager;
    public static PotionGamesX getInstance() { return instance; }
    public Game getGame() { return game; }
    public IConfigurationManager getConfigManager() { return configManager; }
    public ILobbyStateManager getLobbyStateManager() { return lobbyStateManager; }
    public IArenaStateManager getArenaStateManager() { return arenaStateManager; }
    public IItemStateManager getItemStateManager() { return itemStateManager; }
    public ISetupStateManager getSetupStateManager() { return setupStateManager; }
    public IDatabaseManager getDatabaseManager() { return databaseManager; }
    public ISetupHandler getSetupHandler() { return setupHandler; }
    public PlayerScoreboardManager getScoreboardManager() { return scoreboardManager; }

    private static final Logger log = Logger.getLogger("Minecraft");
    private static Economy econ = null;
    private final ItemStack coin = new ItemStack(Material.GOLD_NUGGET);
    private final ItemStack bottle = new ItemStack(Material.GLASS_BOTTLE);
    public static Economy getEconomy() {
        return econ;
    }

    @Override
    public void onEnable() {
        // Register BungeeCord channel for server switching
        getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");

        instance = this;
        setupHandler = new SetupHandler(this);
        joinLobbyHandler = new JoinLobbyHandler(this);
        saveDefaultConfig();

        // Initialize configuration manager
        configManager = new ConfigurationManager(this);
        configManager.onEnable();

        scoreboardManager = new PlayerScoreboardManager(this);

        // Initialize state managers
        lobbyStateManager = new LobbyStateManager();
        lobbyStateManager.onEnable();
        arenaStateManager = new ArenaStateManager();
        arenaStateManager.onEnable();
        itemStateManager = new ItemStateManager();
        itemStateManager.onEnable();
        setupStateManager = new SetupStateManager();
        setupStateManager.onEnable();

        // Initialize database manager
        databaseManager = new DatabaseManager(this, configManager);
        databaseManager.onEnable();

        PluginManager pm = Bukkit.getPluginManager();

        // Register event listeners (refactored from monolithic Events.java)
        // Player-related events
        pm.registerEvents(new PlayerEventListener(this), this);
        pm.registerEvents(new SpectatorEventListener(this), this);
        pm.registerEvents(new ChatEventListener(this), this);
        pm.registerEvents(new ItemDropEventListener(this), this);

        // Block-related events
        pm.registerEvents(new BlockEventListener(this), this);
        pm.registerEvents(new BlockFadeEventListener(this), this);
        pm.registerEvents(new LeavesDecayEventListener(this), this);
        pm.registerEvents(new BlockFlowEventListener(this), this);
        pm.registerEvents(new BucketEventListener(this), this);
        pm.registerEvents(new ExplosionEventListener(this), this);

        // Combat-related events
        pm.registerEvents(new CombatEventListener(this), this);
        pm.registerEvents(new DamageEventListener(this), this);
        pm.registerEvents(new LobbyHungerListener(this), this);
        pm.registerEvents(new DeathEventListener(this), this);

        // Environmental events
        pm.registerEvents(new WeatherEventListener(this), this);
        pm.registerEvents(new CreatureSpawnEventListener(this), this);
        pm.registerEvents(new SignChangeEventListener(), this);
        pm.registerEvents(new ServerListPingEventListener(this), this);

        // Inventory & interaction events
        pm.registerEvents(new StartLockListener(this), this);
        pm.registerEvents(new GameInventoryListener(this), this);
        pm.registerEvents(new GameItemListener(this), this);
        pm.registerEvents(new SetupInteractionListener(this), this);

        // Register new command dispatcher (refactored from monolithic Commands.java)
        CommandDispatcher dispatcher = new CommandDispatcher(this);
        dispatcher.register();
        var pgCommand = getCommand("pg");
        if (pgCommand != null) {
            pgCommand.setExecutor(dispatcher);
            pgCommand.setTabCompleter(dispatcher);
        }

        // Each bootstrap step runs on its own: a broken shop entry must not stop
        // the chest/kit seeding behind it (and vice versa).
        runBootstrapStep("configuration", () -> new BootstrapInitializer(this).initialize());
        runBootstrapStep("chest loot", () -> new ChestLootInitializer(this).seed());
        runBootstrapStep("game data", () -> new EnableBootstrapInitializer(this).initialize());

        // Auto-join first lobby if enabled
        if (configManager.isGameServer() || configManager.isStartOnJoin()) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                game.autoJoinLobby(player);
            }
        }

        if (configManager.isActivateMysql() && !databaseManager.isConnected()) {
            Bukkit.getPluginManager().disablePlugin(this);
        } else {
            getComponentLogger().info(Messages.PluginStartedText());
        }
        UpdateChecker updateChecker = new UpdateChecker(this);
        updateChecker.getRelease(release -> {
            if (release == null) {
                getComponentLogger().info(Messages.UpdateCheckerErrorText());
                return;
            }
            String current = getPluginMeta().getVersion();
            if (!PluginVersion.isNewer(release.tag(), current)) {
                getComponentLogger().info(Messages.UpdateNotAvailableText(current));
                return;
            }
            getComponentLogger().info(Messages.UpdateAvailableText(current, release.tag()));
            if (release.downloadUrl() != null) {
                getComponentLogger().info(Messages.UpdateLinkText(release.downloadUrl()));
            }
            if (configManager.isAutoUpdate() && release.downloadUrl() != null) {
                updateChecker.download(release, result -> {
                    if (result.ok()) {
                        getComponentLogger().info(Messages.UpdateDownloadedText(release.tag()));
                    } else if (result.status() == UpdateInstaller.Status.CHECKSUM_MISMATCH) {
                        getComponentLogger().info(Messages.UpdateChecksumMismatchText());
                    } else {
                        getComponentLogger().info(Messages.UpdateDownloadFailedText(
                            result.detail() == null ? result.status().name() : result.detail()));
                    }
                });
            }
        });
        refreshEconomy();

    }



    private void runBootstrapStep(String name, Runnable step) {
        try {
            step.run();
        } catch (RuntimeException e) {
            getComponentLogger().error(net.kyori.adventure.text.Component.text(
                "Bootstrap step \"" + name + "\" failed - continuing with the rest: " + e.getMessage())
                .color(net.kyori.adventure.text.format.NamedTextColor.RED));
            getLogger().log(java.util.logging.Level.SEVERE, "Bootstrap step " + name + " failed", e);
        }
    }

    @Override
    public void onDisable() {
        log.info(String.format("[%s] Disabled Version %s", getPluginMeta().getName(), getPluginMeta().getVersion()));

        // Put the arena worlds back (blocks + gamerules) before anything is torn
        // down; the normal RESET never runs when the server stops mid-round.
        if (game != null) {
            for (Lobby lobby : game.getLobbies()) {
                try {
                    lobby.restoreWorldState();
                } catch (RuntimeException ex) {
                    log.log(Level.WARNING, "[PotionGamesX] Could not restore lobby " + lobby.getId(), ex);
                }
            }
        }

        // Remove all players from lobbies while managers are still alive,
        // restoring inventories/locations before anything is torn down.
        for (Player player : Bukkit.getOnlinePlayers()) {
            String lobbyId = game.getPlayerLobby(player);
            if (lobbyId != null) {
                onLeaveLobby(player, lobbyId);
            }
        }

        boolean gameServer = configManager != null && (configManager.isGameServer() || configManager.isStartOnJoin());
        if (gameServer) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.kick(Messages.ServerStopped());
            }
        }

        // Shut down managers and database last
        if (lobbyStateManager != null) lobbyStateManager.onDisable();
        if (arenaStateManager != null) arenaStateManager.onDisable();
        if (itemStateManager != null) itemStateManager.onDisable();
        if (setupStateManager != null) setupStateManager.onDisable();
        if (configManager != null) configManager.onDisable();
        if (databaseManager != null) databaseManager.onDisable();

        getComponentLogger().info(Messages.PluginStoppedText());
    }

    /**
     * (Re-)binds the Vault economy. Called on enable and from the reload, because turning
     * {@code pg.rewards.enabled} on and running {@code /pg reload} used to leave the economy
     * unbound - kills and wins paid nothing until the server restarted.
     */
    public void refreshEconomy() {
        if (configManager == null || !configManager.isEnableRewards()) {
            econ = null;
            return;
        }
        if (setupEconomy()) {
            getComponentLogger().info(Messages.EconomyBoundText(econ == null ? "?" : econ.getName()));
            return;
        }
        econ = null;
        // Rewards are a bonus, not the point of the plugin: a missing Vault
        // install must not disable the whole server. Every reward path
        // already checks getEconomy() for null.
        log.warning(String.format(
            "[%s] pg.rewards.enabled is on, but no Vault economy was found - rewards stay inactive.",
            getPluginMeta().getName()));
    }

    private boolean setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        var rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return true;
    }

    public void onLeave(Player p) {
        game.removeActivePlayer(p);
        game.removeSpectatorPlayer(p);
    }

    public void clearEffects(Player player) {
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
    }

    public void onJoinLobby(Player p, String s) {
        joinLobbyHandler.onJoinLobby(p, s);
    }

    public void onLeaveLobby(Player p, String s) {
        try {
            Lobby lobby = game.getLobby(Integer.parseInt(s));
            if (lobby != null) {
                lobby.leave(p);
            }
        } catch (NumberFormatException e) {
            log.log(Level.WARNING, "[PotionGamesX] Invalid lobby ID on leave", e);
        }
        game.removePlayerLobby(p);
        game.removeSpectatorLobby(p);
    }

    /**
     * Full leave flow used by {@code /pg leave} and the leave item: drop the
     * lobby membership, tell the player and, on a game server, move them to the
     * hub. Spectators of a running round use the same path.
     */
    public void leaveLobby(Player player) {
        if (player == null) {
            return;
        }
        Lobby lobby = game.getLobbyByPlayer(player);
        if (lobby != null) {
            lobby.leave(player);
            game.removePlayerLobby(player);
            game.removeSpectatorLobby(player);
            player.sendMessage(Messages.LeaveSuccess());
        } else if (!configManager.isGameServer()) {
            player.sendMessage(Messages.NotInLobby());
            return;
        }

        if (configManager.isGameServer() && configManager.isKickOnLeave()) {
            String hub = getConfig().getString("pg.bungeeServer", "hub");
            BungeeConnector.send(this, player, hub);
        }
    }

    public ItemStack getCoin() { return coin; }
    public ItemStack getBottle() { return bottle; }

}



