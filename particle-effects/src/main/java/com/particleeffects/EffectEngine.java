package com.particleeffects;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Schedules permanent auras and short-lived trigger effects. */
public final class EffectEngine {
    private final ParticleEffectsPlugin plugin;
    private final ParticleRenderer renderer;
    private final Map<UUID, BukkitTask> activeBursts = new ConcurrentHashMap<>();

    public EffectEngine(ParticleEffectsPlugin plugin) {
        this.plugin = plugin;
        this.renderer = new ParticleRenderer(plugin);
    }

    public ParticleRenderer getRenderer() { return renderer; }

    public void start() {
        long interval = Math.max(1, plugin.getConfig().getLong("settings.always-interval-ticks", 2));
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                boolean vanished = plugin.isVanished(player);
                if (vanished && !plugin.getConfig().getBoolean("settings.always-show-in-vanish", false)) continue;
                ParticleEffect effect = plugin.getStorage().get(player.getUniqueId(), EffectType.ALWAYS);
                if (effect != null) renderer.render(player, effect, false);
            }
        }, 1L, interval);
    }

    public void play(Player player, EffectType type) {
        ParticleEffect effect = plugin.getStorage().get(player.getUniqueId(), type);
        if (effect == null) return;
        boolean selfOnly = type == EffectType.VANISH
                && !plugin.getConfig().getBoolean("settings.vanish-effect-visible-to-others", false);
        play(player, effect, type == EffectType.QUIT || type == EffectType.DEATH || type == EffectType.VANISH, selfOnly);
    }

    public void play(Player player, ParticleEffect effect, boolean burst) {
        play(player, effect, burst, false);
    }

    public void play(Player player, ParticleEffect effect, boolean burst, boolean selfOnly) {
        if (player == null || !player.isOnline()) return;
        if (!burst) {
            renderer.render(player, effect, false, selfOnly);
            return;
        }
        BukkitTask old = activeBursts.remove(player.getUniqueId());
        if (old != null) old.cancel();
        long duration = Math.max(1, plugin.getConfig().getLong("settings.burst-duration-seconds", 5)) * 20L;
        long interval = Math.max(1, plugin.getConfig().getLong("settings.burst-interval-ticks", 2));
        // Render immediately so quit/death effects are not lost when the player disconnects.
        renderer.render(player, effect, true, selfOnly);
        final long[] elapsed = {0};
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline() || elapsed[0] >= duration) {
                BukkitTask current = activeBursts.remove(player.getUniqueId());
                if (current != null) current.cancel();
                return;
            }
            renderer.render(player, effect, true, selfOnly);
            elapsed[0] += interval;
        }, interval, interval);
        activeBursts.put(player.getUniqueId(), task);
    }

    public void preview(Player player, ParticleEffect effect) {
        play(player, effect, true);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            BukkitTask task = activeBursts.remove(player.getUniqueId());
            if (task != null) task.cancel();
        }, 60L);
    }

    public void stopAll() {
        activeBursts.values().forEach(BukkitTask::cancel);
        activeBursts.clear();
    }
}
