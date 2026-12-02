package com.particleeffects;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

/** Renders particle shapes using only vanilla Minecraft particles. */
public final class ParticleRenderer {
    private final ParticleEffectsPlugin plugin;
    private boolean selfOnly;

    public ParticleRenderer(ParticleEffectsPlugin plugin) {
        this.plugin = plugin;
    }

    public void render(Player player, ParticleEffect effect, boolean burst) {
        render(player, effect, burst, false);
    }

    public void render(Player player, ParticleEffect effect, boolean burst, boolean selfOnly) {
        if (player == null || !player.isOnline() || player.getWorld() == null) return;
        this.selfOnly = selfOnly;
        Particle particle = effect.resolve();
        if (particle == null) {
            if (plugin.getMissingParticles().add(effect.getId())) {
                plugin.getLogger().warning("Частица для эффекта '" + effect.getId() + "' не найдена в текущем Paper API. Эффект пропущен.");
            }
            return;
        }
        Location base = player.getLocation().clone();
        if (burst || effect.getShape() == EffectShape.BURST) {
            burst(player, base, effect, particle);
            return;
        }

        double phase = (player.getTicksLived() % 360) * Math.PI / 180.0;
        switch (effect.getShape()) {
            case AURA -> aura(player, base, effect, particle);
            case CIRCLE -> circle(player, base, effect, particle, phase);
            case SPIRAL -> spiral(player, base, effect, particle, phase, false);
            case HELIX -> spiral(player, base, effect, particle, phase, true);
            case ORBIT -> orbit(player, base, effect, particle, phase);
            case RAIN -> rain(player, base, effect, particle);
            case COLUMN -> column(player, base, effect, particle);
            case TRAIL -> trail(player, base, effect, particle);
            case WAVE -> wave(player, base, effect, particle, phase);
            case BURST -> burst(player, base, effect, particle);
        }
    }

    private void aura(Player player, Location base, ParticleEffect effect, Particle particle) {
        for (int i = 0; i < 5; i++) {
            double angle = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
            double radius = ThreadLocalRandom.current().nextDouble(0.25, 0.95);
            Location point = base.clone().add(Math.cos(angle) * radius,
                    ThreadLocalRandom.current().nextDouble(0.15, 1.9), Math.sin(angle) * radius);
            spawn(player, point, effect, particle, effect.getCount(), 0.01, 0.01, 0.01);
        }
    }

    private void circle(Player player, Location base, ParticleEffect effect, Particle particle, double phase) {
        for (int i = 0; i < 12; i++) {
            double angle = phase + (Math.PI * 2 * i / 12);
            Location point = base.clone().add(Math.cos(angle) * 0.9, 0.08, Math.sin(angle) * 0.9);
            spawn(player, point, effect, particle, effect.getCount(), 0, 0, 0);
        }
    }

    private void spiral(Player player, Location base, ParticleEffect effect, Particle particle, double phase, boolean doubleHelix) {
        for (int i = 0; i < (doubleHelix ? 2 : 1); i++) {
            double angle = phase + (i * Math.PI);
            Location point = base.clone().add(Math.cos(angle) * 0.75, 0.15 + ((player.getTicksLived() % 36) / 20.0), Math.sin(angle) * 0.75);
            spawn(player, point, effect, particle, effect.getCount(), 0, 0, 0);
        }
    }

    private void orbit(Player player, Location base, ParticleEffect effect, Particle particle, double phase) {
        for (int i = 0; i < 3; i++) {
            double angle = phase * 2 + i * (Math.PI * 2 / 3);
            double y = 0.7 + Math.sin(phase + i * 2) * 0.45;
            Location point = base.clone().add(Math.cos(angle) * 0.8, y, Math.sin(angle) * 0.8);
            spawn(player, point, effect, particle, effect.getCount(), 0, 0, 0);
        }
    }

    private void rain(Player player, Location base, ParticleEffect effect, Particle particle) {
        for (int i = 0; i < 4; i++) {
            double x = ThreadLocalRandom.current().nextDouble(-0.8, 0.8);
            double z = ThreadLocalRandom.current().nextDouble(-0.8, 0.8);
            Location point = base.clone().add(x, ThreadLocalRandom.current().nextDouble(1.4, 2.4), z);
            spawn(player, point, effect, particle, effect.getCount(), 0.015, 0.04, 0.015);
        }
    }

    private void column(Player player, Location base, ParticleEffect effect, Particle particle) {
        double y = 0.2 + ((player.getTicksLived() % 28) / 14.0);
        Location point = base.clone().add(0, y, 0);
        spawn(player, point, effect, particle, effect.getCount(), 0.12, 0.02, 0.12);
    }

    private void trail(Player player, Location base, ParticleEffect effect, Particle particle) {
        if (player.getVelocity().lengthSquared() < 0.002) return;
        Location point = base.clone().subtract(player.getLocation().getDirection().multiply(0.5)).add(0, 0.15, 0);
        spawn(player, point, effect, particle, effect.getCount(), 0.08, 0.04, 0.08);
    }

    private void wave(Player player, Location base, ParticleEffect effect, Particle particle, double phase) {
        double radius = 0.3 + Math.abs(Math.sin(phase)) * 0.8;
        for (int i = 0; i < 8; i++) {
            double angle = (Math.PI * 2 * i / 8);
            Location point = base.clone().add(Math.cos(angle) * radius, 0.15, Math.sin(angle) * radius);
            spawn(player, point, effect, particle, effect.getCount(), 0, 0, 0);
        }
    }

    private void burst(Player player, Location base, ParticleEffect effect, Particle particle) {
        Location point = base.add(0, 0.9, 0);
        spawn(player, point, effect, particle, Math.max(8, effect.getCount() * 5), 0.65, 0.6, 0.65);
    }

    private void spawnToViewerOrWorld(Player viewer, World world, Particle particle, Location location,
                                      int count, double dx, double dy, double dz, Object data) {
        if (selfOnly) {
            if (data != null) viewer.spawnParticle(particle, location, count, dx, dy, dz, 0, data);
            else viewer.spawnParticle(particle, location, count, dx, dy, dz, 0);
        } else {
            if (data != null) world.spawnParticle(particle, location, count, dx, dy, dz, 0, data, false);
            else world.spawnParticle(particle, location, count, dx, dy, dz, 0, null, false);
        }
    }

    private void spawn(Player viewer, Location location, ParticleEffect effect, Particle particle,
                       int count, double dx, double dy, double dz) {
        World world = location.getWorld();
        if (world == null) return;
        try {
            if (particle.name().equals("REDSTONE") || particle.name().equals("DUST")) {
                int rgb = effect.getColor();
                if (rgb == -1) {
                    float hue = ((viewer.getTicksLived() % 360) / 360.0f);
                    Color c = Color.fromRGB(java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF);
                    spawnToViewerOrWorld(viewer, world, particle, location, count, dx, dy, dz,
                            new Particle.DustOptions(c, 1.2f));
                } else {
                    Color c = Color.fromRGB(rgb == 0 ? 0xFFFFFF : rgb);
                    spawnToViewerOrWorld(viewer, world, particle, location, count, dx, dy, dz,
                            new Particle.DustOptions(c, 1.2f));
                }
            } else {
                spawnToViewerOrWorld(viewer, world, particle, location, count, dx, dy, dz, null);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            if (plugin.getMissingParticles().add(effect.getId())) {
                plugin.getLogger().warning("Не удалось создать частицу для эффекта '" + effect.getId() + "': " + ex.getMessage());
            }
        }
    }
}
