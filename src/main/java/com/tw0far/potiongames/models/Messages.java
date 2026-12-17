package com.tw0far.potiongames.models;

import com.tw0far.potiongames.PotionGamesX;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class Messages {
    private static String get(String key, String def) {
        String lang = Settings.language != null ? Settings.language : "en_US";
        String primaryPath = lang + ".messages." + key;
        String value = Settings.messages.getString(primaryPath, null);
        if (value == null) {
            value = Settings.messages.getString("en_US.messages." + key, def);
        }
        return value != null ? value : def;
    }

    private static Component prefix(Component message) {
        return Settings.prefix.append(message);
    }

    /**
     * Console output already carries the plugin name through the logger, so log
     * lines are built without {@link Settings#prefix}.
     */
    private static Component bare(String key, String def, NamedTextColor color) {
        return Component.text(get(key, def)).color(color);
    }

    /**
     * One prefixed line in a given colour. Every user facing message goes through
     * this (or a dedicated accessor), so no output can appear without the prefix.
     */
    public static Component line(String text, NamedTextColor color) {
        return prefix(Component.text(text).color(color));
    }

    /** Plugin name in the brand colours: Potion / Games / X. */
    public static Component PluginName() {
        return Component.text("Potion").color(NamedTextColor.DARK_PURPLE)
            .append(Component.text("Games").color(NamedTextColor.GOLD))
            .append(Component.text("X").color(NamedTextColor.DARK_AQUA));
    }

    public static void seed() {
        String lang = "en_US";
        mergeBundledMessages();
        addDefault(lang, "lobby.added", "Lobby %d added successfully.");
        addDefault(lang, "lobby.added_failed", "Failed to add lobby %d.");
        addDefault(lang, "lobby.removed", "Lobby %d removed successfully.");
        addDefault(lang, "lobby.removed_failed", "Failed to remove lobby %d.");
        addDefault(lang, "arena.added", "Arena %s added successfully. (Lobby: %d)");
        addDefault(lang, "arena.removed", "Arena %s removed successfully. (Lobby: %d)");
        addDefault(lang, "spawn.added", "Spawn %d added successfully. (Arena: %s, Lobby: %d)");
        addDefault(lang, "spawn.removed", "Spawn %d removed successfully. (Arena: %s, Lobby: %d)");
        addDefault(lang, "airdrop.falling_at", "Airdrop is falling at");
        addDefault(lang, "airdrop.falling_here", "Airdrop is falling at your location!");
        addDefault(lang, "arena.could_not_load", "Could not load an arena!");
        addDefault(lang, "arena.forced", "has been forced as arena!");
        addDefault(lang, "arena.not_arena", "is not an arena!");
        addDefault(lang, "arena.not_exists", "This arena does not exist!");
        addDefault(lang, "arena.selector", "Arena-Selector");
        addDefault(lang, "build.toggle", "Build");
        addDefault(lang, "coin.single", "Coin");
        addDefault(lang, "coins.label", "Coins");
        addDefault(lang, "commands.label", "Commands");
        addDefault(lang, "deathmatch.started", "Deathmatch started!");
        addDefault(lang, "deathmatch.starting_in", "Deathmatch is starting in");
        addDefault(lang, "deaths.label", "Deaths");
        addDefault(lang, "duration.label", "Duration");
        addDefault(lang, "error.generic", "An error occurred");
        addDefault(lang, "file.save_failed", "File loading / saving fail! For more information see console.");
        addDefault(lang, "game.already_started", "The game has already started!");
        addDefault(lang, "game.started", "The game has been started!");
        addDefault(lang, "game.not_enough_players", "Not enough players to start the game!");
        addDefault(lang, "game.starts_in", "The game starts in");
        addDefault(lang, "game.waiting", "Waiting for players! [%d/%d]");
        addDefault(lang, "join.already_in_lobby", "You are already in a lobby!");
        addDefault(lang, "join.success", "Successfully joined lobby");
        addDefault(lang, "leave.success", "Successfully left the lobby!");
        addDefault(lang, "command.player_only", "This command can only be used by players!");
        addDefault(lang, "lobby.already_exists", "Lobby %d already exists!");
        addDefault(lang, "arena.already_exists", "Arena %s already exists!");
        addDefault(lang, "kd.label", "K/D");
        addDefault(lang, "kill.reward", "For killing a player you get");
        addDefault(lang, "killed.by", "was killed by");
        addDefault(lang, "died", "died");
        addDefault(lang, "kills.label", "Kills");
        addDefault(lang, "kit.now_have", "You now have the kit");
        addDefault(lang, "kit.selector", "Kit-Selector");
        addDefault(lang, "leave.label", "Leave");
        addDefault(lang, "lobby.does_not_exist", "This lobby does not exist!");
        addDefault(lang, "lobby.invalid_id", "Invalid lobby ID. Must be a positive number.");
        addDefault(lang, "arena.does_not_exist", "This arena does not exist!");
        addDefault(lang, "lobby.full", "This lobby is full!");
        addDefault(lang, "lobby.starting_broadcast", "Lobby %s is starting! Join with /pg join %s");
        addDefault(lang, "lobby.success_set", "Lobby successfully set!");
        addDefault(lang, "lost.label", "Losses");
        addDefault(lang, "no_player_found", "No player found!");
        addDefault(lang, "pause.toggle", "Pause");
        addDefault(lang, "sign.place", "Place");
        addDefault(lang, "sign.wins", "Wins");
        addDefault(lang, "sign.kd", "K/D");
        addDefault(lang, "player.finder", "Player-Finder");
        addDefault(lang, "choose.arena", "Choose Arena");
        addDefault(lang, "choose.lobby", "Choose Lobby");
        addDefault(lang, "lobby.list", "Lobby List");
        addDefault(lang, "choose.lobby_first", "Choose a lobby first!");
        addDefault(lang, "choose.arena_first", "Choose an arena first!");
        addDefault(lang, "permission.no_use", "You don't have permission to use this!");
        addDefault(lang, "spawn.none_to_remove", "No spawns to remove!");
        addDefault(lang, "deathmatch_spawn.none_to_remove", "No deathmatch spawns to remove!");
        addDefault(lang, "setup.add_delete_lobby", "Add(Left)/Del(Right) Lobby");
        addDefault(lang, "setup.add_delete_arena", "Add(Left)/Del(Right) Arena");
        addDefault(lang, "setup.add_delete_spawn", "Add(Left)/Del(Right) Spawn");
        addDefault(lang, "setup.add_delete_deathmatch_spawn", "Add(Left)/Del(Right) Deathmatch-Spawn");
        addDefault(lang, "setup.join_sign", "Set Join-Sign");
        addDefault(lang, "setup.leave_mode", "Leave Setup-Mode");
        addDefault(lang, "sign.prefix", "[PG]");
        addDefault(lang, "lobby.selected", "Lobby %d selected!");
        addDefault(lang, "arena.selected", "Arena %s selected!");
        addDefault(lang, "lobby.invalid_selection", "Invalid lobby selection!");
        addDefault(lang, "players.label", "Players");
        addDefault(lang, "database.not_connected", "Statistics database is not connected. Check the database settings and the console.");
        addDefault(lang, "database.connection_failed", "connection failed!");
        addDefault(lang, "database.mode_changed", "Database mode switched to %s (%s)");
        addDefault(lang, "database.mode_broadcast", "%s switched database mode to %s!");
        addDefault(lang, "status.title", "PotionGamesX Status");
        addDefault(lang, "status.server", "Server");
        addDefault(lang, "status.players_active", "Players Active");
        addDefault(lang, "status.spectators", "Spectators");
        addDefault(lang, "status.total_players", "Total Players");
        addDefault(lang, "status.lobbies", "Lobbies");
        addDefault(lang, "status.no_lobbies", "No active lobbies");
        addDefault(lang, "status.lobby_line", "Lobby %s - Players: %d/%d, Spectators: %d");
        addDefault(lang, "status.database", "Database");
        addDefault(lang, "status.mode", "Mode");
        addDefault(lang, "status.connection", "Connection");
        addDefault(lang, "status.connected", "Connected");
        addDefault(lang, "status.disconnected", "Disconnected");
        addDefault(lang, "setup.not_a_sign", "That is not a sign!");
        addDefault(lang, "kick.not_in_lobby", "%s is not in a lobby!");
        addDefault(lang, "kick.success", "%s has been kicked from lobby %s!");
        addDefault(lang, "kick.notice", "You have been kicked from the lobby by an admin!");
        addDefault(lang, "plugin.started", "Plugin started successfully!");
        addDefault(lang, "plugin.stopped", "Plugin stopped successfully!");
        addDefault(lang, "price.label", "Price");
        addDefault(lang, "random.label", "Random");
        addDefault(lang, "rankwall.could_not_update", "Could not update Rank-Wall!");
        addDefault(lang, "round.nobody_won", "Nobody won this round!");
        addDefault(lang, "round.seconds_remaining", "seconds remaining to end this round!");
        addDefault(lang, "round.minutes_remaining", "minutes remaining to end this round!");
        addDefault(lang, "rounds.label", "Rounds");
        addDefault(lang, "selector.team", "Team-Selector");
        addDefault(lang, "server.stopped", "Server stopped!");
        addDefault(lang, "shop.label", "Shop");
        addDefault(lang, "sign.set", "Sign successfully set!");
        addDefault(lang, "stats.label", "Stats");
        addDefault(lang, "team.already_full", "This team is already full!");
        addDefault(lang, "team.now_in", "You are now in team");
        addDefault(lang, "teleport.to_lobby_in", "Teleporting to lobby in");
        addDefault(lang, "type.arena_name_add", "Type arena name in chat to add it!");
        addDefault(lang, "update.available", "There is a new update available. %s -> %s");
        addDefault(lang, "update.checker_error", "Update-Checker-Error");
        addDefault(lang, "update.not_available", "There is not a new update available.");
        addDefault(lang, "update.download_link", "Download: %s");
        addDefault(lang, "update.download_hint", "Run /pg version download to download it into plugins/update.");
        addDefault(lang, "update.downloaded", "Update %s downloaded to plugins/update - restart the server to apply it.");
        addDefault(lang, "update.download_failed", "Could not download the update: %s");
        addDefault(lang, "update.checksum_mismatch", "The downloaded update did not match the expected checksum and was discarded.");
        addDefault(lang, "update.no_download", "this release has no downloadable jar");
        addDefault(lang, "vote.label", "Votes");
        addDefault(lang, "map.label", "Map");
        addDefault(lang, "bucket.water_not_allowed", "Water buckets are not allowed during games!");
        addDefault(lang, "bucket.fill_not_allowed", "You cannot fill buckets during a game!");
        addDefault(lang, "map.voting", "Voting");
        addDefault(lang, "team.label", "Team");
        addDefault(lang, "kit.label", "Kit");
        addDefault(lang, "time.label", "Time");
        addDefault(lang, "scoreboard.none", "none");
        addDefault(lang, "will_be_played", "will be played!");
        addDefault(lang, "winner.has_won_the_game", "has won the game!");
        addDefault(lang, "won.label", "Wins");
        addDefault(lang, "you.block_above", "You have a block above you!");
        addDefault(lang, "won.reward", "For winning the round you get");
        addDefault(lang, "player.finder_distance", "Blocks away from next player");
        addDefault(lang, "you.not_empty_bottle", "You don't have an empty bottle!");
        addDefault(lang, "you.not_enough_coins", "You don't have enough coins!");

        Settings.messages.options().copyDefaults(true);
        seedMissingTranslations("en_US");
        try {
            Settings.messages.save(Settings.messagesFile);
        } catch (IOException ex) {
            Bukkit.getLogger().warning("[PotionGamesX] Could not save messages.yml: " + ex.getMessage());
        }
    }

    /**
     * Copy every key of the shipped {@code messages.yml} into the user's file
     * when that file does not define it yet.
     *
     * <p>Runs before {@link #seedMissingTranslations(String)}, so an installation
     * that upgrades from an older jar receives the shipped translation of a new
     * key (e.g. the German text) instead of the English in-code fallback. Keys
     * the admin already edited are never touched.</p>
     */
    private static void mergeBundledMessages() {
        PotionGamesX plugin = PotionGamesX.getInstance();
        if (plugin == null) {
            return;
        }
        try (InputStream in = plugin.getResource("messages.yml")) {
            if (in == null) {
                return;
            }
            YamlConfiguration bundled =
                YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String locale : bundled.getKeys(false)) {
                ConfigurationSection section = bundled.getConfigurationSection(locale + ".messages");
                if (section != null) {
                    mergeLocale(Settings.messages, section, locale);
                }
            }
        } catch (IOException | RuntimeException ex) {
            // A broken bundled file would silently leave raw keys in the chat.
            Bukkit.getLogger().warning("[PotionGamesX] Could not merge the bundled messages: " + ex.getMessage());
            // A broken bundled resource must never stop the plugin from starting.
        }
    }

    /** Adds the missing keys of one locale to {@code target}; returns how many were added. */
    static int mergeLocale(FileConfiguration target, ConfigurationSection bundled, String locale) {
        int added = 0;
        for (String key : bundled.getKeys(true)) {
            if (bundled.isConfigurationSection(key)) {
                continue;
            }
            String path = locale + ".messages." + key;
            if (target.get(path) == null) {
                target.set(path, bundled.get(key));
                added++;
            }
        }
        return added;
    }

    /**
     * Fill keys that exist in the source language into every other configured
     * language, so a new message never stays untranslated (and invisible) in
     * an upgraded messages.yml.
     */
    private static void seedMissingTranslations(String sourceLang) {
        Configuration defaults = Settings.messages.getDefaults();
        if (defaults == null) {
            return;
        }
        String prefix = sourceLang + ".messages.";
        for (String root : Settings.messages.getKeys(false)) {
            if (root.equals(sourceLang)) {
                continue;
            }
            if (Settings.messages.getConfigurationSection(root + ".messages") == null) {
                continue;
            }
            for (String path : defaults.getKeys(true)) {
                if (!path.startsWith(prefix)) {
                    continue;
                }
                Object value = defaults.get(path);
                if (value == null) {
                    continue;
                }
                String target = root + ".messages." + path.substring(prefix.length());
                if (Settings.messages.get(target) == null) {
                    Settings.messages.set(target, value);
                }
            }
        }
    }

    private static void addDefault(String lang, String key, String def) {
        String path = lang + ".messages." + key;
        if (Settings.messages.get(path) == null) {
            Settings.messages.addDefault(path, def);
        }
    }

    public static final Component LobbyAdded(int lobbyId) {
        String pattern = get("lobby.added", "Lobby %d added successfully.");
        return prefix(Component.text(String.format(pattern, lobbyId)).color(NamedTextColor.GREEN));
    }

    public static final Component LobbyAddedFailed(int lobbyId) {
        String pattern = get("lobby.added_failed", "Failed to add lobby %d.");
        return prefix(Component.text(String.format(pattern, lobbyId)).color(NamedTextColor.RED));
    }

    public static final Component LobbyRemoved(int lobbyId) {
        String pattern = get("lobby.removed", "Lobby %d removed successfully.");
        return prefix(Component.text(String.format(pattern, lobbyId)).color(NamedTextColor.GREEN));
    }

    public static final Component LobbyRemovedFailed(int lobbyId) {
        String pattern = get("lobby.removed_failed", "Failed to remove lobby %d.");
        return prefix(Component.text(String.format(pattern, lobbyId)).color(NamedTextColor.RED));
    }

    public static final Component ArenaAdded(String arenaName, int lobbyId) {
        String pattern = get("arena.added", "Arena %s added successfully. (Lobby: %d)");
        return prefix(Component.text(String.format(pattern, arenaName, lobbyId)).color(NamedTextColor.GREEN));
    }

    public static final Component ArenaRemoved(String arenaName, int lobbyId) {
        String pattern = get("arena.removed", "Arena %s removed successfully. (Lobby: %d)");
        return prefix(Component.text(String.format(pattern, arenaName, lobbyId)).color(NamedTextColor.GREEN));
    }

    public static final Component SpawnAdded(int spawnId, String arenaName, int lobbyId) {
        String pattern = get("spawn.added", "Spawn %d added successfully. (Arena: %s, Lobby: %d)");
        return prefix(Component.text(String.format(pattern, spawnId, arenaName, lobbyId)).color(NamedTextColor.GREEN));
    }

    public static final Component SpawnRemoved(int spawnId, String arenaName, int lobbyId) {
        String pattern = get("spawn.removed", "Spawn %d removed successfully. (Arena: %s, Lobby: %d)");
        return prefix(Component.text(String.format(pattern, spawnId, arenaName, lobbyId)).color(NamedTextColor.GREEN));
    }

    public static Component AirdropFallingAt(String location) {
        return prefix(Component.text(get("airdrop.falling_at", "Airdrop is falling at") + " " + location).color(NamedTextColor.GOLD));
    }

    public static Component AirdropFallingHere() {
        return prefix(Component.text(get("airdrop.falling_here", "Airdrop is falling at your location!")).color(NamedTextColor.GOLD));
    }

    public static Component ArenaCouldNotLoad() {
        return prefix(Component.text(get("arena.could_not_load", "Could not load an arena!")).color(NamedTextColor.RED));
    }

    public static Component ArenaForced(String arenaName) {
        return prefix(Component.text(arenaName + " " + get("arena.forced", "has been forced as arena!")).color(NamedTextColor.GREEN));
    }

    public static Component ArenaNotArena(String arenaName) {
        return prefix(Component.text(arenaName + " " + get("arena.not_arena", "is not an arena!")).color(NamedTextColor.RED));
    }

    public static Component ArenaNotExists() {
        return prefix(Component.text(get("arena.not_exists", "This arena does not exist!")).color(NamedTextColor.RED));
    }

    public static Component ArenaSelector() {
        return ArenaSelectorSection();
    }

    /**
     * Header line of a section or selector: just the name in grey, prefixed. The legacy release
     * wrapped it in dashes, which pushed the line past the chat width (especially "Arena-Selector"),
     * so the name alone is used everywhere.
     */
    public static Component SectionHeader(String label) {
        return prefix(Component.text(label).color(NamedTextColor.GRAY));
    }

    public static Component ArenaSelectorSection() {
        return SectionHeader(ArenaSelectorText());
    }

    public static Component TeamSelectorSection() {
        return SectionHeader(SelectorTeamText());
    }

    public static Component KitSelectorSection() {
        return SectionHeader(KitSelectorText());
    }

    /** "You have voted for: <arena>" - green label, light purple value. */
    public static Component VotedFor(String arena) {
        return prefix(Component.text(get("vote.you_voted_for", "You have voted for") + ": ")
            .color(NamedTextColor.GREEN))
            .append(Component.text(arena == null ? "" : arena).color(NamedTextColor.LIGHT_PURPLE));
    }

    /** "Votes: <n>" - green label, aqua value. */
    public static Component VoteCount(int votes) {
        return prefix(Component.text(get("vote.label", "Votes") + ": ").color(NamedTextColor.GREEN))
            .append(Component.text(String.valueOf(votes)).color(NamedTextColor.AQUA));
    }

    /** "Players: <current>/<max>" - green label, aqua numbers. */
    public static Component TeamPlayers(int current, int max) {
        return prefix(Component.text(get("team.players", "Players") + ": ").color(NamedTextColor.GREEN))
            .append(Component.text(String.valueOf(current)).color(NamedTextColor.AQUA))
            .append(Component.text("/").color(NamedTextColor.GRAY))
            .append(Component.text(String.valueOf(max)).color(NamedTextColor.AQUA));
    }

    public static String ArenaSelectorText() {
        return get("arena.selector", "Arena-Selector");
    }

    public static Component ArenaSelectorTitle() {
        return prefix(Component.text(ArenaSelectorText()).color(NamedTextColor.DARK_AQUA));
    }

    public static Component ArenaSelectorItem() {
        return Component.text(ArenaSelectorText()).color(NamedTextColor.DARK_AQUA);
    }

    public static Component BuildToggle(boolean enabled) {
        NamedTextColor color = enabled ? NamedTextColor.GREEN : NamedTextColor.RED;
        return prefix(Component.text(get("build.toggle", "Build") + ": " + enabled).color(color));
    }

    public static Component CoinSingle() {
        return prefix(Component.text(get("coin.single", "Coin")).color(NamedTextColor.GOLD));
    }

    /** Display name of the TNT found in loot chests (legacy naming). */
    public static Component TntExtremelyExplosive() {
        return Component.text(get("tnt.extremely_explosive", "Extremely explosive TNT")).color(NamedTextColor.RED);
    }

    /** Hint for a player who joins a running round as spectator. */
    public static Component InSpectatorMode() {
        return prefix(Component.text(get("you.in_spectator_mode",
            "You are in spectator mode.")).color(NamedTextColor.GRAY));
    }

    public static String CoinsText() {
        return get("coins.label", "Coins");
    }

    public static Component CommandsLabel() {
        return prefix(Component.text(get("commands.label", "Commands")).color(NamedTextColor.GRAY));
    }

    public static Component DeathmatchStarted() {
        return prefix(Component.text(get("deathmatch.started", "Deathmatch started!")).color(NamedTextColor.RED));
    }

    public static Component DeathmatchStartingIn(int time) {
        return prefix(Component.text(get("deathmatch.starting_in", "Deathmatch is starting in") + " " + time).color(NamedTextColor.GOLD));
    }

    public static Component ArenaNoSpawn(String arena) {
        return prefix(Component.text(String.format(
            get("arena.no_spawn", "Arena %s has no usable spawn - the round cannot start."), arena)).color(NamedTextColor.RED));
    }

    public static Component ArenaSpawnShortage(String arena, int spawns, int players) {
        return prefix(Component.text(String.format(
            get("arena.spawn_shortage", "Arena %s has only %d spawns for %d players - players share spawn points."),
            arena, spawns, players)).color(NamedTextColor.YELLOW));
    }

    public static Component DeathsLabel(int deaths) {
        return prefix(Component.text(get("deaths.label", "Deaths") + ": ").color(NamedTextColor.GREEN).append(Component.text(deaths).color(NamedTextColor.AQUA)));
    }

    public static String DurationText() {
        return get("duration.label", "Duration");
    }

    public static Component ErrorGeneric() {
        return prefix(Component.text(get("error.generic", "An error occurred")).color(NamedTextColor.RED));
    }

    public static Component FileSaveFailed() {
        return prefix(Component.text(get("file.save_failed", "File loading / saving fail! For more information see console.")).color(NamedTextColor.RED));
    }

    public static Component FileSaveFailedText() {
        return bare("file.save_failed", "File loading / saving failed!", NamedTextColor.RED);
    }

    public static Component GameAlreadyStarted() {
        return prefix(Component.text(get("game.already_started", "The game has already started!")).color(NamedTextColor.RED));
    }

    /** How long the round runs, announced when the players land in the arena. */
    public static Component RoundLength(int minutes) {
        return prefix(Component.text(String.format(get("game.round_length", "This round lasts %s minutes."), minutes))
            .color(NamedTextColor.AQUA));
    }

    /** Round start after the freeze: "The game starts now!". */
    public static Component GameStartsNow() {
        return prefix(Component.text(get("game.starts_now", "The game starts now!")).color(NamedTextColor.GREEN));
    }

    public static Component GameStarted() {
        return prefix(Component.text(get("game.started", "The game has been started!")).color(NamedTextColor.GREEN));
    }

    public static Component GameNotEnoughPlayers() {
        return prefix(Component.text(get("game.not_enough_players", "Not enough players to start the game!")).color(NamedTextColor.RED));
    }

    public static Component GameStartsIn(int time) {
        return prefix(Component.text(get("game.starts_in", "The game starts in") + ": ").color(NamedTextColor.GREEN).append(Component.text(time).color(NamedTextColor.AQUA)));
    }

    public static Component GameWaiting(int players, int minPlayers) {
        return Component.text(String.format(get("game.waiting", "Waiting for players! [%d/%d]"), players, minPlayers)).color(NamedTextColor.GRAY);
    }

    public static Component JoinAlreadyInLobby() {
        return prefix(Component.text(get("join.already_in_lobby", "You are already in a lobby!")).color(NamedTextColor.RED));
    }

    public static Component JoinSuccess() {
        return prefix(Component.text(get("join.success", "Successfully joined lobby")).color(NamedTextColor.GREEN));
    }

    public static Component LeaveSuccess() {
        return prefix(Component.text(get("leave.success", "Successfully left the lobby!")).color(NamedTextColor.GREEN));
    }

    /** Shown when a console-only safe check fails, i.e. by the command dispatcher. */
    public static Component PlayerOnly() {
        return prefix(Component.text(get("command.player_only", "This command can only be used by players!")).color(NamedTextColor.RED));
    }

    public static Component KDLabel(double kd) {
        return prefix(Component.text(get("kd.label", "K/D") + ": ").color(NamedTextColor.GREEN).append(Component.text(kd).color(NamedTextColor.AQUA)));
    }

    /** {@code amount} is already formatted by the economy, e.g. {@code $10} or {@code 10 Coins}. */
    public static Component KillReward(String amount) {
        return prefix(Component.text(get("kill.reward", "For killing a player you get") + " " + amount).color(NamedTextColor.GOLD));
    }

    public static Component KillsLabel(int kills) {
        return prefix(Component.text(get("kills.label", "Kills") + ": ").color(NamedTextColor.GREEN).append(Component.text(kills).color(NamedTextColor.AQUA)));
    }

    public static String KillsText() {
        return get("kills.label", "Kills");
    }

    public static Component MapLabel() {
        return Component.text(get("map.label", "Map")).color(NamedTextColor.DARK_AQUA);
    }

    public static String MapVotingText() {
        return get("map.voting", "Voting");
    }

    public static Component TeamLabel() {
        return Component.text(get("team.label", "Team")).color(NamedTextColor.DARK_AQUA);
    }

    public static Component KitLabel() {
        return Component.text(get("kit.label", "Kit")).color(NamedTextColor.DARK_AQUA);
    }

    /** Capitalised label for the deathmatch sidebar row. */
    public static String AliveLabelCapitalised() {
        return get("scoreboard.alive_label", "Alive");
    }

    /** "12 alive" row in the deathmatch sidebar. */
    public static String AliveLabel() {
        return get("scoreboard.alive", "alive");
    }

    public static Component TimeLabel() {
        return Component.text(get("time.label", "Time")).color(NamedTextColor.DARK_AQUA);
    }

    public static String ScoreboardNoneText() {
        return get("scoreboard.none", "none");
    }

    public static Component KitNowHave() {
        return prefix(Component.text(get("kit.now_have", "You now have the kit")).color(NamedTextColor.GREEN));
    }

    /** "You now have the kit: <kit>" - green label, light purple value (legacy layout). */
    public static Component KitNowHave(String kitName) {
        return prefix(Component.text(get("kit.now_have", "You now have the kit") + ": ")
            .color(NamedTextColor.GREEN))
            .append(Component.text(kitName == null ? "" : kitName).color(NamedTextColor.LIGHT_PURPLE));
    }

    public static String KitSelectorText() {
        return get("kit.selector", "Kit-Selector");
    }

    public static Component KitSelector() {
        return prefix(Component.text(KitSelectorText()).color(NamedTextColor.DARK_AQUA));
    }

    public static Component KitSelectorItem() {
        return Component.text(KitSelectorText()).color(NamedTextColor.DARK_AQUA);
    }

    public static String LeaveText() {
        return get("leave.label", "Leave");
    }

    public static Component LeaveItem() {
        return Component.text(LeaveText()).color(NamedTextColor.DARK_AQUA);
    }

    public static Component LobbyDoesNotExist() {
        return prefix(Component.text(get("lobby.does_not_exist", "This lobby does not exist!")).color(NamedTextColor.RED));
    }

    public static Component LobbyAlreadyExists(int lobbyId) {
        String pattern = get("lobby.already_exists", "Lobby %d already exists!");
        return prefix(Component.text(String.format(pattern, lobbyId)).color(NamedTextColor.RED));
    }

    public static Component InvalidLobbyId() {
        return prefix(Component.text(get("lobby.invalid_id", "Invalid lobby ID. Must be a positive number.")).color(NamedTextColor.RED));
    }

    public static Component LobbyFull() {
        return prefix(Component.text(get("lobby.full", "This lobby is full!")).color(NamedTextColor.RED));
    }

    /** Shown by commands that need the sender to be in a lobby. */
    public static Component NotInLobby() {
        return line(get("lobby.not_in_lobby", "You are not in a lobby!"), NamedTextColor.RED);
    }

    public static String LobbyNoSpawnText() {
        return get("lobby.no_spawn", "This lobby has no usable spawn - please tell an admin.");
    }

    /** Kick text shown while the proxy moves the player. */
    public static Component LobbyConnecting(String server) {
        return Component.text(String.format(get("lobby.connecting", "Connecting to %s..."), server))
            .color(NamedTextColor.GREEN);
    }

    public static Component LobbyStartingBroadcast(String lobbyId) {
        String pattern = get("lobby.starting_broadcast", "Lobby %s is starting! Join with /pg join %s");
        return prefix(Component.text(String.format(pattern, lobbyId, lobbyId)).color(NamedTextColor.GRAY));
    }

    public static Component ArenaDoesNotExist() {
        return prefix(Component.text(get("arena.does_not_exist", "This arena does not exist!")).color(NamedTextColor.RED));
    }

    public static Component ArenaAlreadyExists(String arenaName) {
        String pattern = get("arena.already_exists", "Arena %s already exists!");
        return prefix(Component.text(String.format(pattern, arenaName)).color(NamedTextColor.RED));
    }

    /** Confirmation of {@code /pg setcountdown}. */
    public static Component CountdownSet(int seconds) {
        return prefix(Component.text(String.format(get("setup.countdown_set",
            "Countdown set to %d seconds."), seconds)).color(NamedTextColor.GREEN));
    }

    /** Confirmation for the global default written by {@code /pg setcountdown}. */
    public static Component CountdownSetDefault(int seconds) {
        return prefix(Component.text(String.format(get("setup.countdown_set_default",
            "Default countdown set to %d seconds (lobbies without their own value follow)."), seconds))
            .color(NamedTextColor.GREEN));
    }

    /** Rejected value for {@code /pg setcountdown}. */
    public static Component CountdownInvalid(int max) {
        return prefix(Component.text(String.format(get("setup.countdown_invalid",
            "Use a countdown between 1 and %d seconds."), max)).color(NamedTextColor.RED));
    }

    public static String HelpSetcountdownText() {
        return get("help.setcountdown", "/pg setcountdown <seconds> - Change the lobby countdown");
    }

    public static Component LobbySuccessSet() {
        return prefix(Component.text(get("lobby.success_set", "Lobby successfully set!")).color(NamedTextColor.GREEN));
    }

    public static Component LossesLabel(int losses) {
        return prefix(Component.text(get("lost.label", "Losses") + ": ").color(NamedTextColor.GREEN).append(Component.text(losses).color(NamedTextColor.AQUA)));
    }

    public static Component NoPlayerFound() {
        return prefix(Component.text(get("no_player_found", "No player found!")).color(NamedTextColor.YELLOW));
    }

    public static Component PauseToggle(boolean paused) {
        NamedTextColor color = paused ? NamedTextColor.GREEN : NamedTextColor.RED;
        return prefix(Component.text(get("pause.toggle", "Pause") + ": " + paused).color(color));
    }

    public static Component SignPlace(int place) {
        return Component.text(get("sign.place", "Place") + ": #" + place);
    }

    public static Component SignWins(int wins) {
        return Component.text(get("sign.wins", "Wins") + ": " + wins);
    }

    public static Component SignKD(double kd) {
        return Component.text(get("sign.kd", "K/D") + ": " + kd);
    }

    public static Component PlayerFinder() {
        return prefix(Component.text(get("player.finder", "Player-Finder")).color(NamedTextColor.DARK_AQUA));
    }

    public static String PlayerFinderText() {
        return get("player.finder", "Player-Finder");
    }

    public static Component ChooseArenaTitle() {
        return prefix(Component.text(get("choose.arena", "Choose Arena")).color(NamedTextColor.DARK_AQUA));
    }

    public static Component ChooseArenaLabel() {
        return Component.text(get("choose.arena", "Choose Arena")).color(NamedTextColor.DARK_AQUA);
    }

    public static String ChooseArenaText() {
        return get("choose.arena", "Choose Arena");
    }

    public static Component ChooseLobbyTitle() {
        return prefix(Component.text(get("choose.lobby", "Choose Lobby")).color(NamedTextColor.DARK_AQUA));
    }

    public static Component ChooseLobbyLabel() {
        return Component.text(get("choose.lobby", "Choose Lobby")).color(NamedTextColor.DARK_AQUA);
    }

    public static Component LobbyListTitle() {
        return prefix(Component.text(get("lobby.list", "Lobby List")).color(NamedTextColor.DARK_AQUA));
    }

    public static Component ChooseLobbyFirst() {
        return prefix(Component.text(get("choose.lobby_first", "Choose a lobby first!")).color(NamedTextColor.YELLOW));
    }

    public static Component ChooseArenaFirst() {
        return prefix(Component.text(get("choose.arena_first", "Choose an arena first!")).color(NamedTextColor.YELLOW));
    }

    public static Component PermissionNoUse() {
        return prefix(Component.text(get("permission.no_use", "You don't have permission to use this!")).color(NamedTextColor.RED));
    }

    public static Component NoSpawnsToRemove() {
        return prefix(Component.text(get("spawn.none_to_remove", "No spawns to remove!")).color(NamedTextColor.YELLOW));
    }

    public static Component NoDeathmatchSpawnsToRemove() {
        return prefix(Component.text(get("deathmatch_spawn.none_to_remove", "No deathmatch spawns to remove!")).color(NamedTextColor.YELLOW));
    }

    public static Component SetupAddDeleteLobbyLabel() {
        return Component.text(get("setup.add_delete_lobby", "Add(Left)/Del(Right) Lobby")).color(NamedTextColor.DARK_AQUA);
    }

    public static Component SetupAddDeleteArenaLabel() {
        return Component.text(get("setup.add_delete_arena", "Add(Left)/Del(Right) Arena")).color(NamedTextColor.DARK_AQUA);
    }

    public static Component SetupAddDeleteSpawnLabel() {
        return Component.text(get("setup.add_delete_spawn", "Add(Left)/Del(Right) Spawn")).color(NamedTextColor.DARK_AQUA);
    }

    public static Component SetupAddDeleteDeathmatchSpawnLabel() {
        return Component.text(get("setup.add_delete_deathmatch_spawn", "Add(Left)/Del(Right) Deathmatch-Spawn")).color(NamedTextColor.DARK_AQUA);
    }

    public static Component SetupJoinSignLabel() {
        return Component.text(get("setup.join_sign", "Set Join-Sign")).color(NamedTextColor.DARK_AQUA);
    }

    public static Component SetupLeaveModeLabel() {
        return Component.text(get("setup.leave_mode", "Leave Setup-Mode")).color(NamedTextColor.DARK_AQUA);
    }

    public static Component SignPrefix() {
        return Component.text(get("sign.prefix", "[PG]")).color(NamedTextColor.GOLD);
    }

    public static Component LobbySelected(int lobbyId) {
        return prefix(Component.text(String.format(get("lobby.selected", "Lobby %d selected!"), lobbyId)).color(NamedTextColor.GREEN));
    }

    public static Component ArenaSelected(String arenaName) {
        return prefix(Component.text(String.format(get("arena.selected", "Arena %s selected!"), arenaName)).color(NamedTextColor.GREEN));
    }

    public static Component InvalidLobbySelection() {
        return prefix(Component.text(get("lobby.invalid_selection", "Invalid lobby selection!")).color(NamedTextColor.RED));
    }

    public static String PlayersText() {
        return get("players.label", "Players");
    }

    public static Component PluginStarted() {
        return prefix(Component.text(get("plugin.started", "Plugin started successfully!")).color(NamedTextColor.GREEN));
    }

    public static Component PluginStartedText() {
        return bare("plugin.started", "Plugin started successfully!", NamedTextColor.GREEN);
    }

    public static Component PluginStopped() {
        return prefix(Component.text(get("plugin.stopped", "Plugin stopped successfully!")).color(NamedTextColor.RED));
    }

    public static Component PluginStoppedText() {
        return bare("plugin.stopped", "Plugin stopped successfully!", NamedTextColor.RED);
    }

    public static Component PriceLabel() {
        return prefix(Component.text(get("price.label", "Price")).color(NamedTextColor.GOLD));
    }

    /** Plain label for item lore; {@link #PriceLabel()} carries the chat prefix. */
    public static String PriceLabelText() {
        return get("price.label", "Price");
    }

    public static String RandomText() {
        return get("random.label", "Random");
    }

    public static Component RandomItem() {
        return Component.text(RandomText()).color(NamedTextColor.DARK_PURPLE);
    }

    public static Component RankwallCouldNotUpdate() {
        return prefix(Component.text(get("rankwall.could_not_update", "Could not update Rank-Wall!")).color(NamedTextColor.RED));
    }

    public static Component RankwallCouldNotUpdateText() {
        return bare("rankwall.could_not_update", "Could not update Rank-Wall!", NamedTextColor.RED);
    }

    public static Component RoundNobodyWon() {
        return prefix(Component.text(get("round.nobody_won", "Nobody won this round!")).color(NamedTextColor.YELLOW));
    }

    public static Component RoundSecondsRemaining(int seconds) {
        return prefix(Component.text(seconds + " " + get("round.seconds_remaining", "seconds remaining to end this round!")).color(NamedTextColor.GOLD));
    }

    public static Component RoundMinutesRemaining(int minutes) {
        return prefix(Component.text(minutes + " " + get("round.minutes_remaining", "minutes remaining to end this round!")).color(NamedTextColor.GOLD));
    }

    public static Component RoundsLabel(int rounds) {
        return prefix(Component.text(get("rounds.label", "Rounds") + ": ").color(NamedTextColor.GREEN).append(Component.text(rounds).color(NamedTextColor.AQUA)));
    }

    public static Component SelectorTeamTitle() {
        return prefix(Component.text(SelectorTeamText()).color(NamedTextColor.DARK_AQUA));
    }

    public static String SelectorTeamText() {
        return get("selector.team", "Team-Selector");
    }

    public static Component SelectorTeamItem() {
        return Component.text(SelectorTeamText()).color(NamedTextColor.DARK_AQUA);
    }

    public static Component ServerStopped() {
        return prefix(Component.text(get("server.stopped", "Server stopped!")).color(NamedTextColor.RED));
    }

    public static String ShopText() {
        return get("shop.label", "Shop");
    }

    public static Component ShopTitle() {
        return prefix(Component.text(ShopText()).color(NamedTextColor.DARK_AQUA));
    }

    public static Component SignSet() {
        return prefix(Component.text(get("sign.set", "Sign successfully set!")).color(NamedTextColor.GREEN));
    }

    public static String StatsText() {
        return get("stats.label", "Stats");
    }

    public static Component StatsLabel() {
        return prefix(Component.text(StatsText()).color(NamedTextColor.GRAY));
    }

    public static Component StatsItem() {
        return Component.text(StatsText()).color(NamedTextColor.DARK_AQUA);
    }

    public static Component TeamAlreadyFull() {
        return prefix(Component.text(get("team.already_full", "This team is already full!")).color(NamedTextColor.RED));
    }

    /** "You are now in team: <team>" - green label, light purple value (legacy layout). */
    public static Component TeamNowIn(String teamName) {
        return prefix(Component.text(get("team.now_in", "You are now in team") + ": ")
            .color(NamedTextColor.GREEN))
            .append(Component.text(teamName == null ? "" : teamName).color(NamedTextColor.LIGHT_PURPLE));
    }

    public static String TeamNowInText() {
        return get("team.now_in", "You are now in team");
    }

    public static Component TeleportToLobbyIn(int time) {
        return prefix(Component.text(get("teleport.to_lobby_in", "Teleporting to lobby in") + " " + time).color(NamedTextColor.YELLOW));
    }

    public static Component TypeArenaNameAdd() {
        return prefix(Component.text(get("type.arena_name_add", "Type arena name in chat to add it!")).color(NamedTextColor.YELLOW));
    }

    public static Component VersionCurrent(String version) {
        return prefix(Component.text(String.format(get("version.current", "Running version %s"), version))
            .color(NamedTextColor.GRAY));
    }

    public static Component UpdateAvailable(String currentVersion, String newVersion) {
        return prefix(Component.text(String.format(get("update.available", "A new version is available: %s -> %s"), currentVersion, newVersion)).color(NamedTextColor.GREEN));
    }

    public static Component UpdateAvailableText(String currentVersion, String newVersion) {
        return Component.text(String.format(get("update.available", "A new version is available: %s -> %s"),
            currentVersion, newVersion)).color(NamedTextColor.GREEN);
    }

    /** Clickable download link for the update notice. */
    public static Component UpdateLink(String url) {
        String label = String.format(get("update.download_link", "Download: %s"), url);
        return prefix(Component.text(label).color(NamedTextColor.AQUA)
            .clickEvent(ClickEvent.openUrl(url))
            .hoverEvent(HoverEvent.showText(Component.text(url))));
    }

    /** Plain download link for the console (no click event there). */
    public static Component UpdateLinkText(String url) {
        return Component.text(String.format(get("update.download_link", "Download: %s"), url)).color(NamedTextColor.AQUA);
    }

    public static String UpdateNoDownloadText() {
        return get("update.no_download", "this release has no downloadable jar");
    }

    public static Component UpdateDownloadHint() {
        return prefix(Component.text(get("update.download_hint", "Run /pg version download to download it into plugins/update.")).color(NamedTextColor.GRAY));
    }

    public static Component UpdateDownloaded(String version) {
        return prefix(Component.text(String.format(get("update.downloaded", "Update %s downloaded to plugins/update - restart the server to apply it."), version)).color(NamedTextColor.GREEN));
    }

    public static Component UpdateDownloadedText(String version) {
        return Component.text(String.format(get("update.downloaded", "Update %s downloaded to plugins/update - restart the server to apply it."), version)).color(NamedTextColor.GREEN);
    }

    public static Component UpdateDownloadFailed(String reason) {
        return prefix(Component.text(String.format(get("update.download_failed", "Could not download the update: %s"), reason)).color(NamedTextColor.RED));
    }

    public static Component UpdateDownloadFailedText(String reason) {
        return Component.text(String.format(get("update.download_failed", "Could not download the update: %s"), reason)).color(NamedTextColor.RED);
    }

    public static Component UpdateChecksumMismatch() {
        return prefix(Component.text(get("update.checksum_mismatch", "The downloaded update did not match the expected checksum and was discarded.")).color(NamedTextColor.RED));
    }

    public static Component UpdateChecksumMismatchText() {
        return Component.text(get("update.checksum_mismatch", "The downloaded update did not match the expected checksum and was discarded.")).color(NamedTextColor.RED);
    }

    public static Component UpdateCheckerError() {
        return prefix(Component.text(get("update.checker_error", "Could not check for updates.")).color(NamedTextColor.RED));
    }

    public static Component UpdateCheckerErrorText() {
        return bare("update.checker_error", "Could not check for updates.", NamedTextColor.RED);
    }

    public static Component UpdateNotAvailable() {
        return prefix(Component.text(get("update.not_available", "You are running the latest version.")).color(NamedTextColor.GRAY));
    }

    public static Component UpdateNotAvailableText(String currentVersion) {
        return Component.text(get("update.not_available", "You are running the latest version.") + " " + currentVersion)
            .color(NamedTextColor.GRAY);
    }

    public static Component VoteResultsHeader(int votes) {
        return prefix(Component.text(String.format(get("vote.results_header", "Votes (%d)"), votes))
            .color(NamedTextColor.GOLD));
    }

    public static Component VoteResultLine(String arena, int votes) {
        return prefix(Component.text(String.format(get("vote.result_line", "%s: %d"), arena, votes))
            .color(NamedTextColor.AQUA));
    }

    public static String VoteClosedText() {
        return get("vote.closed", "Voting is closed for this round.");
    }

    public static String VoteText() {
        return get("vote.label", "Votes");
    }

    public static Component WillBePlayed(String arena) {
        return prefix(Component.text(arena + " " + get("will_be_played", "will be played!")).color(NamedTextColor.GOLD));
    }

    public static Component WinnerHasWonTheGame(String winner) {
        return prefix(Component.text(winner + " " + get("winner.has_won_the_game", "has won the game!")).color(NamedTextColor.GOLD));
    }

    public static Component WinsLabel(int wins) {
        return prefix(Component.text(get("won.label", "Wins") + ": ").color(NamedTextColor.GREEN).append(Component.text(wins).color(NamedTextColor.AQUA)));
    }

    public static Component YouBlockAbove() {
        return prefix(Component.text(get("you.block_above", "You have a block above you!")).color(NamedTextColor.YELLOW));
    }

    /** {@code amount} is already formatted by the economy, e.g. {@code $100} or {@code 100 Coins}. */
    public static Component WinReward(String amount) {
        return prefix(Component.text(get("won.reward", "For winning the round you get") + " " + amount).color(NamedTextColor.GOLD));
    }

    public static Component PlayerFinderDistance(int distance) {
        return prefix(Component.text(get("player.finder_distance", "Blocks away from next player") + ": ").color(NamedTextColor.GREEN).append(Component.text(distance).color(NamedTextColor.AQUA)));
    }

    public static Component YouNotEmptyBottle() {
        return prefix(Component.text(get("you.not_empty_bottle", "You don't have an empty bottle!")).color(NamedTextColor.RED));
    }

    public static Component YouNotEnoughCoins() {
        return prefix(Component.text(get("you.not_enough_coins", "You don't have enough coins!")).color(NamedTextColor.RED));
    }

    public static String StatusTitleText() { return get("status.title", "PotionGamesX Status"); }
    public static String StatusServerText() { return get("status.server", "Server"); }
    public static String StatusPlayersActiveText() { return get("status.players_active", "Players Active"); }
    public static String StatusSpectatorsText() { return get("status.spectators", "Spectators"); }
    public static String StatusTotalPlayersText() { return get("status.total_players", "Total Players"); }
    public static String StatusLobbiesText() { return get("status.lobbies", "Lobbies"); }
    public static String StatusNoLobbiesText() { return get("status.no_lobbies", "No active lobbies"); }
    public static String StatusDatabaseText() { return get("status.database", "Database"); }
    public static String StatusDeathmatchText() { return get("status.deathmatch", "DM %d spawns"); }
    public static String StatusNoDeathmatchText() { return get("status.no_deathmatch", "no deathmatch"); }
    public static String StatusModeText() { return get("status.mode", "Mode"); }
    public static String StatusConnectionText() { return get("status.connection", "Connection"); }
    public static String StatusConnectedText() { return get("status.connected", "Connected"); }
    public static String StatusDisconnectedText() { return get("status.disconnected", "Disconnected"); }

    /** One lobby line of /pg status: players/maxPlayers plus the spectator count. */
    public static String StatusLobbyLine(String lobbyId, int players, int maxPlayers, int spectators) {
        return String.format(get("status.lobby_line", "Lobby %s - Players: %d/%d, Spectators: %d"),
                lobbyId, players, maxPlayers, spectators);
    }

    public static String DatabaseConnectionFailedText() {
        return get("database.connection_failed", "connection failed!");
    }

    public static Component DatabaseModeChanged(String dbType, boolean connected) {
        String state = connected ? StatusConnectedText() : DatabaseConnectionFailedText();
        return prefix(Component.text(String.format(get("database.mode_changed", "Database mode switched to %s (%s)"),
                dbType, state)).color(connected ? NamedTextColor.GREEN : NamedTextColor.RED));
    }

    public static Component DatabaseModeBroadcast(String player, String dbType) {
        return prefix(Component.text(String.format(get("database.mode_broadcast", "%s switched database mode to %s!"),
                player, dbType)).color(NamedTextColor.YELLOW));
    }

    public static Component DatabaseNotConnected() {
        return prefix(Component.text(get("database.not_connected",
                "Statistics database is not connected. Check the database settings and the console."))
            .color(NamedTextColor.RED));
    }

    public static String BucketWaterNotAllowedText() { return get("bucket.water_not_allowed", "Water buckets are not allowed during games!"); }
    public static String BucketFillNotAllowedText() { return get("bucket.fill_not_allowed", "You cannot fill buckets during a game!"); }
    public static String CommandExecutionErrorText() { return get("command.execution_error", "An error occurred while executing this command!"); }
    public static String CommandUnknownText() { return get("command.unknown", "Unknown command! Use /pg help for help."); }
    public static String DiedText() { return get("died", "died"); }
    public static String HeadLookBlock1Text() { return get("head.look_block_1", "Look at a block to set the 1st place head."); }
    public static String HeadLookBlock2Text() { return get("head.look_block_2", "Look at a block to set the 2nd place head."); }
    public static String HeadLookBlock3Text() { return get("head.look_block_3", "Look at a block to set the 3rd place head."); }
    public static String HeadSet1Text() { return get("head.set_1", "1st place head set."); }
    public static String HeadSet2Text() { return get("head.set_2", "2nd place head set."); }
    public static String HeadSet3Text() { return get("head.set_3", "3rd place head set."); }
    public static String HelpAddarenaText() { return get("help.addarena", "/pg addarena <lobbynumber> <arenaname> - Add an arena"); }
    public static String HelpAdddeathmatchText() { return get("help.adddeathmatch", "/pg adddeathmatch <lobbynumber> <arenaname> - Add a deathmatch spawn"); }
    public static String HelpAddlobbyText() { return get("help.addlobby", "/pg addlobby <lobbynumber> - Add a lobby"); }
    public static String HelpAddspawnText() { return get("help.addspawn", "/pg addspawn <lobbynumber> <arenaname> - Add a spawn"); }
    public static String HelpBuildText() { return get("help.build", "/pg build - Activate build mode"); }
    public static String HelpConfigText() { return get("help.config", "/pg config - View current configuration"); }
    public static String HelpDatabaseText() { return get("help.database", "/pg database - Toggle database mode (MySQL/SQLite)"); }
    public static String HelpDellobbyText() { return get("help.dellobby", "/pg dellobby <lobbynumber> - Remove a lobby"); }
    public static String HelpForceText() { return get("help.force", "/pg force [arenaname] - Force an arena"); }
    public static String HelpGameserverText() { return get("help.gameserver", "/pg gameserver - Toggle gameserver mode (true/false)"); }
    public static String HelpHeadText() { return get("help.head", "/pg headp1(2;3) - Add Player Head to Stats-Wall"); }
    public static String HelpJoinText() { return get("help.join", "/pg join # - Join a game"); }
    /** Aggregated stats-wall sign line (signp1..3). */
    public static String HelpSignpText() { return get("help.signp", "/pg signp1|signp2|signp3 - Add a player sign to the stats wall"); }
    public static Component KickNotInLobby(String player) {
        return prefix(Component.text(String.format(get("kick.not_in_lobby", "%s is not in a lobby!"), player))
            .color(NamedTextColor.RED));
    }
    public static Component KickSuccess(String player, String lobbyId) {
        return prefix(Component.text(String.format(get("kick.success", "%s has been kicked from lobby %s!"), player, lobbyId))
            .color(NamedTextColor.YELLOW));
    }
    public static Component KickedNotice() {
        return prefix(Component.text(get("kick.notice", "You have been kicked from the lobby by an admin!"))
            .color(NamedTextColor.RED));
    }
    public static String HelpKickText() { return get("help.kick", "/pg kick <player> - Remove player from lobby"); }
    public static String HelpLeaveText() { return get("help.leave", "/pg leave - Leave the game"); }
    public static String HelpListText() { return get("help.list", "/pg list - List of all lobbies"); }
    public static String HelpPauseText() { return get("help.pause", "/pg pause - Pause timer/countdown"); }
    public static String HelpReloadText() { return get("help.reload", "/pg reload - Reload all configs"); }
    public static String HelpDelarenaText() { return get("help.delarena", "/pg delarena <lobbynumber> <arenaname> - Remove an arena"); }
    public static String HelpDelspawnText() { return get("help.delspawn", "/pg delspawn <lobbynumber> <arenaname> - Remove last spawn"); }
    public static String HelpDeldeathmatchText() { return get("help.deldeathmatch", "/pg deldeathmatch <lobbynumber> <arenaname> - Remove last deathmatch spawn"); }
    public static String HelpSetupText() { return get("help.setup", "/pg setup - Set up plugin"); }
    public static String HelpSignText() { return get("help.sign", "/pg sign <lobby> - Set the join sign (look at a sign)"); }
    public static String HelpStartText() { return get("help.start", "/pg start - Set lobby countdown to 10"); }
    public static String HelpStatsText() { return get("help.stats", "/pg stats [player] - Show player stats"); }
    public static String HelpStatusText() { return get("help.status", "/pg status - Show server status and active lobbies"); }
    public static String HelpTopText() { return get("help.top", "/pg top [type] - Show leaderboard (kills/deaths/wins/kd)"); }
    public static String HelpVersionText() { return get("help.version", "/pg version - Show your and latest version of plugin"); }
    public static String HeadLookBlockText(int place) {
        return get("head.look_block_" + place, "Look at a block to set the " + place + (place == 1 ? "st" : place == 2 ? "nd" : "rd") + " place head.");
    }

    public static String HeadSetText(int place) {
        return get("head.set_" + place, place + (place == 1 ? "st" : place == 2 ? "nd" : "rd") + " place head set.");
    }

    public static String SignLookSignText(int place) {
        return get("sign.look_sign_" + place, "Look at a sign to set the " + place + (place == 1 ? "st" : place == 2 ? "nd" : "rd") + " place sign.");
    }

    public static String SignSetText(int place) {
        return get("sign.set_" + place, place + (place == 1 ? "st" : place == 2 ? "nd" : "rd") + " place sign set.");
    }

    public static String KilledByText() { return get("killed.by", "was killed by"); }
    public static String ListNoLobbiesText() { return get("list.no_lobbies", "No lobbies available."); }
    public static String SetupDisabledText() { return get("setup.disabled", "Setup mode disabled."); }
    public static String SetupEnabledText() { return get("setup.enabled", "Setup mode enabled."); }
    public static String SetupNotASignText() { return get("setup.not_a_sign", "That is not a sign!"); }
    public static String SetupNoBlockInRangeText() { return get("setup.no_block_in_range", "No block in range to set as join sign."); }
    public static String SetupNoDeathmatchSpawnsText() { return get("setup.no_deathmatch_spawns", "No deathmatch spawns are configured for that arena."); }
    public static String SetupNoSpawnsText() { return get("setup.no_spawns", "No spawns are configured for that arena."); }
    public static String SignLookSign1Text() { return get("sign.look_sign_1", "Look at a sign to set the 1st place sign."); }
    public static String SignLookSign2Text() { return get("sign.look_sign_2", "Look at a sign to set the 2nd place sign."); }
    public static String SignLookSign3Text() { return get("sign.look_sign_3", "Look at a sign to set the 3rd place sign."); }
    public static String SignSet1Text() { return get("sign.set_1", "1st place sign set."); }
    public static String SignSet2Text() { return get("sign.set_2", "2nd place sign set."); }
    public static String SignSet3Text() { return get("sign.set_3", "3rd place sign set."); }

    // Command output that used to be hardcoded in the command classes.
    public static String NoPermissionText() { return get("command.no_permission", "You don't have permission to use this command!"); }
    public static String ReloadingText() { return get("command.reloading", "Starting plugin reload... this may take a moment."); }
    public static String ReloadFailedText() { return get("command.reload_failed", "Plugin reload failed! Check console for details."); }
    public static String ReloadErrorText() { return get("command.reload_error", "Unexpected error during reload!"); }
    public static String PluginReloadedText() { return get("plugin.reloaded", "Plugin successfully reloaded!"); }
    public static String SelectLobbyFirstText() { return get("setup.select_lobby_first", "Please select a lobby first!"); }

    /**
     * The /pg help line for one command. Incomplete commands print exactly the line
     * that /pg help shows for them, so both stay identical.
     */
    public static Component CommandHelp(String command) {
        return Settings.prefix.append(Component.text(CommandHelpText(command)).color(NamedTextColor.RED));
    }

    /** Plain text form of {@link #CommandHelp(String)}, for {@code ICommand#getUsage()}. */
    public static String CommandHelpText(String command) {
        return get("help." + command, "/pg " + command);
    }

    public static String InvalidLobbyIdText() { return get("command.invalid_lobby_id", "Invalid lobby ID. Must be a number."); }
    public static String ConfigHeaderText() { return get("config.header", "PotionGamesX Configuration"); }
    public static String ConfigSectionCoreText() { return get("config.section_core", "Core"); }
    public static String ConfigSectionDefaultsText() { return get("config.section_defaults", "Defaults"); }
    public static String ConfigSectionFeaturesText() { return get("config.section_features", "Features"); }
    public static String ConfigLanguageText() { return get("config.language", "Language"); }
    public static String ConfigGameServerText() { return get("config.game_server", "Game Server Mode"); }
    public static String ConfigDatabaseModeText() { return get("config.database_mode", "Database Mode"); }
    public static String ConfigCountdownText() { return get("config.countdown", "Countdown"); }
    public static String ConfigStartDelayText() { return get("config.start_delay", "Start freeze"); }
    public static String ConfigRoundTimeText() { return get("config.round_time", "Round Time"); }
    public static String ConfigMaxPlayersText() { return get("config.max_players", "Max Players"); }
    public static String ConfigMinPlayersText() { return get("config.min_players", "Min Players"); }
    public static String ConfigTeamSizeText() { return get("config.team_size", "Team Size"); }
    public static String ConfigTeamsText() { return get("config.teams", "Teams"); }
    public static String ConfigKitsText() { return get("config.kits", "Kits"); }
    public static String ConfigShopText() { return get("config.shop", "Shop"); }
    public static String ConfigAirdropsText() { return get("config.airdrops", "Airdrops"); }
    public static String ConfigDeathmatchText() { return get("config.deathmatch", "Deathmatch"); }
    public static String ConfigScoreboardText() { return get("config.scoreboard", "Scoreboard"); }

    public static String GameServerStateText() { return get("gameserver.state", "GameServer mode is now %s"); }
    public static String GameServerStateOtherText() { return get("gameserver.state_other", "%s switched GameServer mode to %s!"); }
    public static String GameServerEnabledText() { return get("gameserver.enabled", "enabled"); }
    public static String GameServerDisabledText() { return get("gameserver.disabled", "disabled"); }

    public static String TopHeaderText() { return get("top.header", "Top 10 Players by %s"); }
    /** Startup / reload line once the Vault economy is bound. */
    public static String EconomyBoundText(String name) {
        return String.format(get("economy.bound", "Vault economy bound: %s"), name);
    }

    public static String TopUsageText() { return get("top.usage", "Choose a leaderboard type: /pg top <kills|deaths|wins|kd>"); }
    public static String TopUnknownTypeText() { return get("top.unknown_type", "Unknown leaderboard type: %s"); }
    public static String TopKillsText() { return get("top.kills", "Kills"); }
    public static String TopDeathsText() { return get("top.deaths", "Deaths"); }
    public static String TopWinsText() { return get("top.wins", "Wins"); }
    public static String TopKdText() { return get("top.kd", "K/D Ratio"); }
    public static String TopNoDataText() { return get("top.no_data", "Unable to read leaderboard data right now."); }
    public static String TopEmptyText() { return get("top.empty", "No leaderboard entries found yet."); }
    public static String TopFailedText() { return get("top.failed", "Failed to load leaderboard data."); }

}

