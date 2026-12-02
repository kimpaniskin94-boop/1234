package com.particleeffects;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/** Integration layer for LuckPerms groups and permission nodes. */
public final class GroupProvider {
    private final ParticleEffectsPlugin plugin;
    private LuckPerms luckPerms;

    public GroupProvider(ParticleEffectsPlugin plugin) {
        this.plugin = plugin;
        RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) luckPerms = provider.getProvider();
    }

    public boolean isLuckPermsAvailable() { return luckPerms != null; }

    public Set<String> getGroups(Player player) {
        Set<String> result = new LinkedHashSet<>();
        if (luckPerms != null) {
            // PlayerAdapter is the supported way to obtain the live user for an online player.
            // Resolve the full inheritance tree so parent groups (e.g. admin inherits staff)
            // also receive their configured effects.
            User user = luckPerms.getPlayerAdapter(Player.class).getUser(player);
            if (user != null) {
                for (Group group : user.getInheritedGroups(user.getQueryOptions())) {
                    result.add(group.getName());
                }
            }
        } else {
            // Fallback: match known group name permission nodes, including standard group.<name>
            for (String group : plugin.getConfig().getConfigurationSection("groups") == null
                    ? Collections.<String>emptySet()
                    : plugin.getConfig().getConfigurationSection("groups").getKeys(false)) {
                if (player.hasPermission("group." + group)) result.add(group);
            }
        }
        return result;
    }

    public Set<String> getKnownGroups() {
        Set<String> result = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (luckPerms != null) {
            for (Group group : luckPerms.getGroupManager().getLoadedGroups()) result.add(group.getName());
        }
        result.addAll(plugin.getStorage().getConfiguredGroups());
        return result;
    }

    /** Adds effect and trigger permission nodes to the LuckPerms group. */
    public CompletableFuture<Boolean> grantGroup(String groupName, ParticleEffect effect, EffectType type) {
        if (luckPerms == null) return CompletableFuture.completedFuture(false);
        Group group = luckPerms.getGroupManager().getGroup(groupName);
        if (group == null) return CompletableFuture.completedFuture(false);
        group.data().add(Node.builder(effect.getPermission()).build());
        group.data().add(Node.builder(type.getPermission()).build());
        return luckPerms.getGroupManager().saveGroup(group).thenApply(ignored -> true);
    }

    public CompletableFuture<Boolean> revokeGroup(String groupName, ParticleEffect effect, EffectType type) {
        if (luckPerms == null) return CompletableFuture.completedFuture(false);
        Group group = luckPerms.getGroupManager().getGroup(groupName);
        if (group == null) return CompletableFuture.completedFuture(false);
        group.data().remove(Node.builder(effect.getPermission()).build());
        group.data().remove(Node.builder(type.getPermission()).build());
        return luckPerms.getGroupManager().saveGroup(group).thenApply(ignored -> true);
    }
}
