package com.tw0far.potiongames.bootstrap;

import com.tw0far.potiongames.PotionGamesX;
import com.tw0far.potiongames.managers.IItemStateManager;
import com.tw0far.potiongames.models.Messages;
import com.tw0far.potiongames.models.GameStates;
import com.tw0far.potiongames.models.Settings;
import com.tw0far.potiongames.util.PotionSerialization;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class EnableBootstrapInitializer {
    private final PotionGamesX plugin;

    public EnableBootstrapInitializer(PotionGamesX plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        syncShop();
        syncKits();
        configureCoin(plugin);
        initializeLobbies();
        checkProxyMode();
    }

    /**
     * A game server without proxy mode cannot move players to {@code pg.bungeeServer}; the
     * plugin message is accepted and silently dropped, so nobody ever leaves the server.
     */
    private void checkProxyMode() {
        if (!plugin.getConfigManager().isGameServer()) {
            return;
        }
        boolean leavesTheServer = plugin.getConfigManager().isKickOnRoundEnd()
            || plugin.getConfigManager().isKickOnLeave();
        if (leavesTheServer && !com.tw0far.potiongames.util.BungeeConnector.available(plugin)) {
            String hub = plugin.getConfig().getString("pg.bungeeServer", "hub");
            plugin.getLogger().warning("[PotionGamesX] pg.gameServer is true and players are meant to leave "
                + "the server, but proxy mode is off (BungeeCord/Velocity is not enabled on this server) or no "
                + "proxy is connected. Instead of a transfer to '" + hub + "' the players are disconnected "
                + "with the hub message.");
        }
    }

    private void syncShop() {
        IItemStateManager ism = plugin.getItemStateManager();

        for (int i = 0; i < ism.getShopItemsRaw().size(); i++) {
            String potionPath = "pg.potions." + (i + 1);
            Settings.shopdata.addDefault(potionPath, ism.getShopItemsRaw().get(i));
            Settings.shopdata.addDefault(potionPath + ".name", ism.getShopItemsRaw().get(i));
            Settings.shopdata.addDefault(potionPath + ".shoppotion", ism.getShopPotionsRaw().get(i));
            Settings.shopdata.addDefault(potionPath + ".shoppotiontype", ism.getShopPotionTypesRaw().get(i));
            Settings.shopdata.addDefault(potionPath + ".kit", ism.getShopKitsRaw().get(i));
            Settings.shopdata.addDefault(potionPath + ".cost", ism.getShopCostsRaw().get(i));
            Settings.shopdata.addDefault(potionPath + ".sale", ism.getShopSalesRaw().get(i));
        }
        Settings.shopdata.options().copyDefaults(true);

        for (int i = 0; i < ism.getShopItemsRaw().size(); i++) {
            String potionPath = "pg.potions." + (i + 1);
            String name = Settings.shopdata.getString(potionPath + ".name");
            if (name != null) ism.getShopItemsRaw().set(i, name);

            PotionEffect effect = PotionSerialization.deserializePotionEffect(Settings.shopdata.get(potionPath + ".shoppotion"), ism.getShopItemsRaw().get(i));
            if (effect != null) ism.getShopPotionsRaw().set(i, effect);

            ItemStack item = PotionSerialization.deserializeItemStack(Settings.shopdata.get(potionPath + ".shoppotiontype"));
            if (item != null) ism.getShopPotionTypesRaw().set(i, item);

            String kit = Settings.shopdata.getString(potionPath + ".kit");
            if (kit != null) ism.getShopKitsRaw().set(i, kit);

            if (Settings.shopdata.get(potionPath + ".cost") instanceof Integer cost) ism.getShopCostsRaw().set(i, cost);
            if (Settings.shopdata.get(potionPath + ".sale") instanceof Integer sale) ism.getShopSalesRaw().set(i, sale);
        }

        try {
            Settings.shopdata.save(Settings.shopFile);
            com.tw0far.potiongames.util.LobbyFileWriter.save();
        } catch (IOException ex) {
            sendError(ex);
        }

        rebuildShopFromFileIfEmpty(ism);
    }

    /**
     * Safety net for an empty in-memory shop (a reload that cleared the lists
     * before seeding failed, a hand-edited shop.yml): read the entries straight
     * from the file. Without it the shop GUI opens without a single item and
     * looks broken.
     */
    private void rebuildShopFromFileIfEmpty(IItemStateManager ism) {
        if (!ism.getShopItemsRaw().isEmpty()) {
            return;
        }
        var potions = Settings.shopdata.getConfigurationSection("pg.potions");
        if (potions == null) {
            return;
        }
        List<String> shop = new ArrayList<>();
        List<PotionEffect> effects = new ArrayList<>();
        List<ItemStack> types = new ArrayList<>();
        List<String> kits = new ArrayList<>();
        List<Integer> costs = new ArrayList<>();
        List<Integer> sales = new ArrayList<>();
        for (String key : potions.getKeys(false)) {
            var entry = potions.getConfigurationSection(key);
            if (entry == null) {
                continue;
            }
            String name = entry.getString("name", key);
            PotionEffect effect = PotionSerialization.deserializePotionEffect(entry.get("shoppotion"), name);
            ItemStack type = PotionSerialization.deserializeItemStack(entry.get("shoppotiontype"));
            if (effect == null || type == null) {
                continue;
            }
            shop.add(name);
            effects.add(effect);
            types.add(type);
            kits.add(entry.getString("kit", ""));
            costs.add(entry.getInt("cost", 4));
            sales.add(entry.getInt("sale", 0));
        }
        if (shop.isEmpty()) {
            plugin.getLogger().warning("[PotionGamesX] shop.yml has no usable entries - the shop GUI stays empty.");
            return;
        }
        ism.replaceShop(shop, effects, types, kits, costs, sales);
        plugin.getLogger().info("[PotionGamesX] Shop rebuilt from shop.yml: " + shop.size() + " entries.");
    }

    private void syncKits() {
        IItemStateManager ism = plugin.getItemStateManager();
        ism.getKitplayersRaw().put(Messages.RandomText(), 0);
        for (String all : ism.getKitsRaw()) {
            ism.getKitplayersRaw().put(all, 0);
        }

        int kititem = 1;
        for (int i = 0; i < ism.getKitsRaw().size(); i++) {
            String kitPath = "pg.kits." + kititem;
            if (Settings.kitdata.get(kitPath) == null) {
                Settings.kitdata.addDefault(kitPath, ism.getKitsRaw().get(kititem - 1));
                Settings.kitdata.addDefault(kitPath + ".name", ism.getKitsRaw().get(kititem - 1));
                Settings.kitdata.options().copyDefaults(true);
            } else {
                ism.getKitsRaw().set(kititem - 1, Settings.kitdata.getString(kitPath + ".name"));
            }
            kititem++;
        }

        try {
            Settings.kitdata.save(Settings.kitsFile);
        } catch (IOException ex) {
            sendError(ex);
        }
    }

    private void configureCoin(PotionGamesX plugin) {
        ItemStack coin = plugin.getCoin();
        ItemMeta coinmeta = coin.getItemMeta();
        if (coinmeta == null) {
            plugin.getLogger().warning("[PotionGamesX] Coin ItemMeta is null, skipping coin configuration");
            return;
        }
        coinmeta.displayName(Messages.CoinSingle());
        coin.setItemMeta(coinmeta);
    }

    private void initializeLobbies() {
        new RankWallUpdater(plugin).start();

        var ism = plugin.getItemStateManager();
        ism.getKitplayersRaw().put(Messages.RandomText(), 0);
        for (String kit : ism.getKitsRaw()) {
            ism.getKitplayersRaw().put(kit, 0);
        }

        for (var gameLobby : plugin.getGame().getLobbies()) {
            int lobby = gameLobby.getId();
            String s = Integer.toString(lobby);
            var asm = plugin.getArenaStateManager();

            // Build mode starts disabled each boot; the Lobby model owns all other
            // per-lobby settings (loaded via LobbyConfig from lobbies.yml).
            plugin.getLobbyStateManager().setBuildAllowed(s, false);

            // Team selector state: team size and one empty slot per team. The
            // Lobby model owns the calculation, so runtime-created lobbies get
            // the same state without a restart.
            syncLobbyConfig(s, "teamSize", 2, value -> { });
            gameLobby.syncTeamSelector();

            plugin.getLobbyStateManager().setGameState(s, GameStates.WAITING);
            gameLobby.startTick();
        }
    }

    private <T> void syncLobbyConfig(String lobbyId, String key, T defaultValue, Consumer<T> setter) {
        String path = "pg.lobbies." + lobbyId + "." + key;
        if (Settings.lobbies.get(path) == null) {
            Settings.lobbies.addDefault(path, defaultValue);
            Settings.lobbies.options().copyDefaults(true);
            com.tw0far.potiongames.util.LobbyFileWriter.save();
            return;
        }
        @SuppressWarnings("unchecked")
        T value = (T) Settings.lobbies.get(path);
        setter.accept(value);
    }

    private void sendError(IOException ex) {
        plugin.getComponentLogger().info(Settings.prefix.append(
                Messages.FileSaveFailed().append(Component.text(": " + ex.getMessage()).color(NamedTextColor.RED))
        ));
    }
}
