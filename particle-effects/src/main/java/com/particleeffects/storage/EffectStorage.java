package com.particleeffects.storage;

import com.particleeffects.EffectType;
import com.particleeffects.ParticleEffect;
import com.particleeffects.ParticleEffectsPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

/** Persists per-player effect selections in data.yml. */
public final class EffectStorage {
    private final ParticleEffectsPlugin plugin;
    private final File file;
    private YamlConfiguration data;

    public EffectStorage(ParticleEffectsPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
        load();
    }

    public synchronized void load() {
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Не удалось создать data.yml: " + e.getMessage());
            }
        }
        data = YamlConfiguration.loadConfiguration(file);
    }

    public synchronized void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить data.yml: " + e.getMessage());
        }
    }

    private String playerPath(UUID uuid, EffectType type) {
        return "players." + uuid + "." + type.getId();
    }

    public synchronized void set(UUID uuid, EffectType type, ParticleEffect effect) {
        data.set(playerPath(uuid, type), effect == null ? null : effect.getId());
        save();
    }

    public synchronized ParticleEffect get(UUID uuid, EffectType type) {
        String id = data.getString(playerPath(uuid, type));
        return ParticleEffect.fromId(id);
    }

    public synchronized Map<EffectType, ParticleEffect> getAll(UUID uuid) {
        EnumMap<EffectType, ParticleEffect> result = new EnumMap<>(EffectType.class);
        for (EffectType type : EffectType.values()) {
            ParticleEffect effect = get(uuid, type);
            if (effect != null) result.put(type, effect);
        }
        return result;
    }

    public synchronized void clear(UUID uuid) {
        data.set("players." + uuid, null);
        save();
    }

    public synchronized Set<UUID> getPlayerIds() {
        Set<UUID> ids = new HashSet<>();
        ConfigurationSection section = data.getConfigurationSection("players");
        if (section == null) return ids;
        for (String key : section.getKeys(false)) {
            try { ids.add(UUID.fromString(key)); } catch (IllegalArgumentException ignored) { }
        }
        return ids;
    }

    public synchronized boolean hasAny(UUID uuid) {
        return !getAll(uuid).isEmpty();
    }

    public synchronized void assignConfiguredGroup(Player player) {
        ConfigurationSection groups = plugin.getConfig().getConfigurationSection("groups");
        if (groups == null) return;
        for (String group : plugin.getGroupProvider().getGroups(player)) {
            ConfigurationSection section = groups.getConfigurationSection(group.toLowerCase(Locale.ROOT));
            if (section == null) continue;
            for (EffectType type : EffectType.values()) {
                ParticleEffect configured = ParticleEffect.fromId(section.getString(type.getId()));
                if (configured == null) continue;
                if (plugin.getConfig().getBoolean("settings.group-effects-overwrite", false)
                        || get(player.getUniqueId(), type) == null) {
                    data.set(playerPath(player.getUniqueId(), type), configured.getId());
                }
            }
        }
        save();
    }

    /** Config-backed group assignments for setups without LuckPerms. */
    public synchronized void setGroup(String group, EffectType type, ParticleEffect effect) {
        plugin.getConfig().set("groups." + group.toLowerCase(Locale.ROOT) + "." + type.getId(), effect == null ? null : effect.getId());
        plugin.saveConfig();
    }

    public synchronized void removeGroup(String group, EffectType type) {
        plugin.getConfig().set("groups." + group.toLowerCase(Locale.ROOT) + "." + type.getId(), null);
        plugin.saveConfig();
    }

    public synchronized Set<String> getConfiguredGroups() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("groups");
        if (section == null) return Collections.emptySet();
        return new TreeSet<>(String.CASE_INSENSITIVE_ORDER) {{ addAll(section.getKeys(false)); }};
    }
}
