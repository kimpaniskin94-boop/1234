package com.particleeffects;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Locale;

public final class PlayerEffectsListener implements Listener {
    private final ParticleEffectsPlugin plugin;
    public PlayerEffectsListener(ParticleEffectsPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            plugin.getStorage().assignConfiguredGroup(player);
            plugin.syncVanishState(player);
            plugin.getEngine().play(player, EffectType.JOIN);
        }, 1L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getEngine().play(player, EffectType.QUIT);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        plugin.getEngine().play(player, EffectType.DEATH);
    }

    /** Trigger a delayed re-check after a vanish command (command plugins vary widely). */
    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String command = event.getMessage().toLowerCase(Locale.ROOT).split("\\s+", 2)[0];
        command = command.substring(1);
        if (!(command.endsWith("vanish") || command.equals("v") || command.equals("ev") || command.equals("pv"))) return;
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.checkVanishTransition(player);
        }, 2L);
    }
}
