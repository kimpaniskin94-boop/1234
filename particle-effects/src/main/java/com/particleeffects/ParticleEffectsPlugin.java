package com.particleeffects;

import com.particleeffects.commands.EffectsCommand;
import com.particleeffects.gui.EffectsMenu;
import com.particleeffects.storage.EffectStorage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class ParticleEffectsPlugin extends JavaPlugin {
    private EffectStorage storage;
    private GroupProvider groupProvider;
    private EffectEngine engine;
    private EffectsMenu menu;
    private org.bukkit.configuration.file.YamlConfiguration messages;
    private final Set<String> missingParticles = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Boolean> vanishStates = new ConcurrentHashMap<>();
    private BukkitTask vanishTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        saveResource("messages.yml", false);
        reloadMessages();
        groupProvider = new GroupProvider(this);
        storage = new EffectStorage(this);
        engine = new EffectEngine(this);
        menu = new EffectsMenu(this);
        getServer().getPluginManager().registerEvents(menu, this);
        getServer().getPluginManager().registerEvents(new PlayerEffectsListener(this), this);
        EffectsCommand command = new EffectsCommand(this);
        Objects.requireNonNull(getCommand("effects"), "effects command missing from plugin.yml").setExecutor(command);
        getCommand("effects").setTabCompleter(command);
        engine.start();
        startVanishMonitor();
        for (Player player : Bukkit.getOnlinePlayers()) {
            storage.assignConfiguredGroup(player);
            vanishStates.put(player.getUniqueId(), isVanished(player));
        }
        boolean essentialsLoaded = Bukkit.getPluginManager().getPlugin("Essentials") != null;
        getLogger().info("ParticleEffects включён. Загружено эффектов: " + ParticleEffect.values().length
                + ", LuckPerms: " + (groupProvider.isLuckPermsAvailable() ? "подключён" : "не найден")
                + ", EssentialsX: " + (essentialsLoaded ? "обнаружен" : "не найден (ваниш через Essentials API недоступен)"));
    }

    @Override
    public void onDisable() {
        if (vanishTask != null) vanishTask.cancel();
        if (engine != null) engine.stopAll();
        if (storage != null) storage.save();
    }

    private void startVanishMonitor() {
        long interval = Math.max(10, getConfig().getLong("settings.vanish-check-interval-ticks", 20));
        vanishTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                checkVanishTransition(player);
            }
        }, interval, interval);
    }

    /**
     * Best-effort integration with Essentials, SuperVanish, PremiumVanish, common metadata,
     * and Bukkit invisible state. Works without linking against any vanish plugin.
     */
    public boolean isVanished(Player player) {
        try {
            if (player.hasMetadata("vanished")) {
                for (MetadataValue value : player.getMetadata("vanished")) if (value.asBoolean()) return true;
            }
            if (player.hasMetadata("vanish")) {
                for (MetadataValue value : player.getMetadata("vanish")) if (value.asBoolean()) return true;
            }
        } catch (Throwable ignored) { }

        // Essentials API if present: Essentials#getUser(Player)#isVanished().
        try {
            org.bukkit.plugin.Plugin essentials = Bukkit.getPluginManager().getPlugin("Essentials");
            if (essentials != null && essentials.isEnabled()) {
                Method getUser = essentials.getClass().getMethod("getUser", Player.class);
                Object user = getUser.invoke(essentials, player);
                if (user != null) {
                    Method isVanished = user.getClass().getMethod("isVanished");
                    if (Boolean.TRUE.equals(isVanished.invoke(user))) return true;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }

        // Fallback for vanish providers which hide players but do not publish a common
        // API/metadata marker. Do not treat plain invisibility potions as vanish.
        return player.hasPermission("vanish.vanish") && player.isInvisible();
    }

    public void syncVanishState(Player player) {
        vanishStates.put(player.getUniqueId(), isVanished(player));
    }

    public void checkVanishTransition(Player player) {
        boolean now = isVanished(player);
        boolean was = vanishStates.getOrDefault(player.getUniqueId(), false);
        if (now && !was) engine.play(player, EffectType.VANISH);
        vanishStates.put(player.getUniqueId(), now);
    }

    public void reloadPlugin() {
        reloadConfig();
        reloadMessages();
        storage.load();
    }

    public void reloadMessages() {
        messages = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(
                new java.io.File(getDataFolder(), "messages.yml"));
    }

    public void send(org.bukkit.command.CommandSender sender, String key, String... replacements) {
        String text = messages == null ? key : messages.getString(key, key);
        String prefix = messages == null ? "§6Эффекты §8| §r" : messages.getString("prefix", "§6Эффекты §8| §r");
        if (text == null) text = key;
        if (!key.equals("help") && !key.startsWith("help.")) text = prefix + text;
        for (int i = 0; i + 1 < replacements.length; i += 2) text = text.replace(replacements[i], replacements[i + 1]);
        sender.sendMessage(color(text));
    }

    public void sendHelp(org.bukkit.command.CommandSender sender) {
        List<String> lines = messages == null ? List.of("§e/effects §7— открыть меню") : messages.getStringList("help");
        for (String line : lines) sender.sendMessage(color(line));
    }

    public String color(String text) { return text == null ? "" : text.replace('&', '§'); }
    public EffectStorage getStorage() { return storage; }
    public GroupProvider getGroupProvider() { return groupProvider; }
    public EffectEngine getEngine() { return engine; }
    public EffectsMenu getMenu() { return menu; }
    public Set<String> getMissingParticles() { return missingParticles; }
}
