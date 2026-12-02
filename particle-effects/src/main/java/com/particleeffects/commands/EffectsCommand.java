package com.particleeffects.commands;

import com.particleeffects.EffectType;
import com.particleeffects.ParticleEffect;
import com.particleeffects.ParticleEffectsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public final class EffectsCommand implements CommandExecutor, TabCompleter {
    private final ParticleEffectsPlugin plugin;
    public EffectsCommand(ParticleEffectsPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!sender.hasPermission("particleeffects.use")) { plugin.send(sender, "no-permission"); return true; }
            if (!(sender instanceof Player player)) { plugin.send(sender, "only-player"); return true; }
            plugin.getMenu().openMain(player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("vanish") && args.length > 1) {
            setVanish(sender, args);
            return true;
        }
        EffectType directType = EffectType.fromId(sub);
        if (directType != null) {
            if (!(sender instanceof Player player)) { plugin.send(sender, "only-player"); return true; }
            if (!sender.hasPermission("particleeffects.use")) { plugin.send(sender, "no-permission"); return true; }
            if (!player.hasPermission(directType.getPermission())) { plugin.send(sender, "no-access-trigger", "%trigger%", directType.getId()); return true; }
            plugin.getMenu().openEffects(player, directType, 0);
            return true;
        }

        switch (sub) {
            case "help", "?" -> plugin.sendHelp(sender);
            case "set", "give" -> setPlayer(sender, args);
            case "remove", "unset" -> removePlayer(sender, args);
            case "clear" -> clearPlayer(sender, args);
            case "list", "info" -> list(sender, args);
            case "givegroup", "groupgive" -> giveGroup(sender, args);
            case "removegroup", "groupremove" -> removeGroup(sender, args);
            case "groups" -> groups(sender);
            case "vanish" -> setVanish(sender, args);
            case "preview", "test" -> preview(sender, args);
            case "reload" -> reload(sender);
            default -> plugin.send(sender, "unknown-subcommand");
        }
        return true;
    }

    private void setPlayer(CommandSender sender, String[] args) {
        if (!can(sender, "particleeffects.give")) return;
        if (args.length < 3 || args.length > 4) { usage(sender, "/effects give <игрок> <эффект> [триггер]"); return; }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) { plugin.send(sender, "player-not-found", "%player%", args[1]); return; }
        ParticleEffect effect = findEffect(sender, args[2]);
        if (effect == null) return;
        EffectType type = findType(sender, args.length == 4 ? args[3] : "always");
        if (type == null) return;
        plugin.getStorage().set(target.getUniqueId(), type, effect);
        plugin.send(sender, "effect-set", "%effect%", effect.getDefaultName(), "%player%", target.getName(), "%trigger%", type.getDisplayName());
        if (target != sender) plugin.send(target, "effect-set-self", "%effect%", effect.getDefaultName(), "%trigger%", type.getDisplayName());
    }

    private void removePlayer(CommandSender sender, String[] args) {
        if (!can(sender, "particleeffects.remove")) return;
        if (args.length < 2 || args.length > 4) { usage(sender, "/effects remove <игрок> [эффект] [триггер]"); return; }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) { plugin.send(sender, "player-not-found", "%player%", args[1]); return; }
        if (args.length == 2) {
            plugin.getStorage().clear(target.getUniqueId());
            plugin.send(sender, "effects-cleared", "%player%", target.getName());
            return;
        }
        ParticleEffect effect = findEffect(sender, args[2]);
        if (effect == null) return;
        EffectType type = findType(sender, args.length == 4 ? args[3] : "always");
        if (type == null) return;
        ParticleEffect current = plugin.getStorage().get(target.getUniqueId(), type);
        if (current != null && current != effect) {
            plugin.send(sender, "effect-not-found", "%effect%", args[2]);
            return;
        }
        plugin.getStorage().set(target.getUniqueId(), type, null);
        plugin.send(sender, "effect-removed", "%effect%", effect.getDefaultName(), "%player%", target.getName(), "%trigger%", type.getDisplayName());
    }

    private void clearPlayer(CommandSender sender, String[] args) {
        if (!can(sender, "particleeffects.remove")) return;
        if (args.length != 2) { usage(sender, "/effects clear <игрок>"); return; }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) { plugin.send(sender, "player-not-found", "%player%", args[1]); return; }
        plugin.getStorage().clear(target.getUniqueId());
        plugin.send(sender, "effects-cleared", "%player%", target.getName());
    }

    private void list(CommandSender sender, String[] args) {
        if (!sender.hasPermission("particleeffects.list") && !sender.hasPermission("particleeffects.admin")) { plugin.send(sender, "no-permission"); return; }
        if (args.length == 2 && args[1].equalsIgnoreCase("effects")) {
            sender.sendMessage(plugin.color("§6Доступные эффекты: §f" + ParticleEffect.allIds()));
            return;
        }
        Player target;
        if (args.length == 1 && sender instanceof Player player) target = player;
        else if (args.length == 2) target = Bukkit.getPlayerExact(args[1]);
        else { usage(sender, "/effects list [игрок|effects]"); return; }
        if (target == null) { plugin.send(sender, "player-not-found", "%player%", args.length > 1 ? args[1] : ""); return; }
        sender.sendMessage(plugin.color("§6Эффекты игрока §e" + target.getName() + "§6:"));
        boolean any = false;
        for (EffectType type : EffectType.values()) {
            ParticleEffect effect = plugin.getStorage().get(target.getUniqueId(), type);
            if (effect != null) {
                any = true;
                sender.sendMessage(plugin.color(" §8• §e" + type.getDisplayName() + "§7: §f" + effect.getDefaultName() + " §8(" + effect.getId() + ")"));
            }
        }
        if (!any) sender.sendMessage(plugin.color(" §7Эффекты не выбраны."));
    }

    private void giveGroup(CommandSender sender, String[] args) {
        if (!can(sender, "particleeffects.givegroup")) return;
        if (args.length < 3 || args.length > 4) { usage(sender, "/effects givegroup <группа> <эффект> [триггер]"); return; }
        String group = args[1];
        ParticleEffect effect = findEffect(sender, args[2]);
        if (effect == null) return;
        EffectType type = findType(sender, args.length == 4 ? args[3] : "always");
        if (type == null) return;

        plugin.getStorage().setGroup(group, type, effect);
        if (!plugin.getGroupProvider().isLuckPermsAvailable()) {
            plugin.send(sender, "luckperms-not-found");
        } else {
            plugin.getGroupProvider().grantGroup(group, effect, type).whenComplete((found, error) -> Bukkit.getScheduler().runTask(plugin, () -> {
                if (error != null || !Boolean.TRUE.equals(found)) plugin.send(sender, "group-not-found", "%group%", group);
                else plugin.send(sender, "group-effect-set", "%group%", group, "%effect%", effect.getDefaultName(), "%trigger%", type.getDisplayName());
            }));
        }
        // Apply immediately to online members; future joins receive the group config as well.
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (plugin.getGroupProvider().getGroups(online).stream().anyMatch(group::equalsIgnoreCase)) {
                plugin.getStorage().set(online.getUniqueId(), type, effect);
            }
        }
    }

    private void removeGroup(CommandSender sender, String[] args) {
        if (!can(sender, "particleeffects.givegroup")) return;
        if (args.length < 3 || args.length > 4) { usage(sender, "/effects removegroup <группа> <эффект> [триггер]"); return; }
        String group = args[1];
        ParticleEffect effect = findEffect(sender, args[2]);
        if (effect == null) return;
        EffectType type = findType(sender, args.length == 4 ? args[3] : "always");
        if (type == null) return;
        plugin.getStorage().removeGroup(group, type);
        if (plugin.getGroupProvider().isLuckPermsAvailable()) {
            plugin.getGroupProvider().revokeGroup(group, effect, type).whenComplete((found, error) -> Bukkit.getScheduler().runTask(plugin, () -> {
                if (error != null || !Boolean.TRUE.equals(found)) plugin.send(sender, "group-not-found", "%group%", group);
                else plugin.send(sender, "group-effect-removed", "%group%", group, "%effect%", effect.getDefaultName(), "%trigger%", type.getDisplayName());
            }));
        } else plugin.send(sender, "group-effect-removed", "%group%", group, "%effect%", effect.getDefaultName(), "%trigger%", type.getDisplayName());
    }

    private void groups(CommandSender sender) {
        if (!sender.hasPermission("particleeffects.admin")) { plugin.send(sender, "no-permission"); return; }
        Set<String> groups = plugin.getGroupProvider().getKnownGroups();
        sender.sendMessage(plugin.color("§6Группы: §f" + (groups.isEmpty() ? "не найдены" : String.join(", ", groups))));
        sender.sendMessage(plugin.color("§7Конфигурация групп находится в plugins/ParticleEffects/config.yml → groups."));
    }

    private void setVanish(CommandSender sender, String[] args) {
        if (!can(sender, "particleeffects.vanish")) return;
        if (args.length != 3) { usage(sender, "/effects vanish <игрок> <эффект>"); return; }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) { plugin.send(sender, "player-not-found", "%player%", args[1]); return; }
        ParticleEffect effect = findEffect(sender, args[2]);
        if (effect == null) return;
        plugin.getStorage().set(target.getUniqueId(), EffectType.VANISH, effect);
        plugin.send(sender, "vanish-effect-set", "%player%", target.getName(), "%effect%", effect.getDefaultName());
    }

    private void preview(CommandSender sender, String[] args) {
        if (!sender.hasPermission("particleeffects.preview")) { plugin.send(sender, "no-permission"); return; }
        if (!(sender instanceof Player player)) { plugin.send(sender, "only-player"); return; }
        if (args.length != 2) { usage(sender, "/effects preview <эффект>"); return; }
        ParticleEffect effect = findEffect(sender, args[1]);
        if (effect != null) {
            plugin.getEngine().preview(player, effect);
            plugin.send(sender, "preview-started", "%effect%", effect.getDefaultName());
        }
    }

    private void reload(CommandSender sender) {
        if (!can(sender, "particleeffects.reload")) return;
        plugin.reloadPlugin();
        plugin.send(sender, "reloaded");
    }

    private boolean can(CommandSender sender, String permission) {
        if (sender.hasPermission("particleeffects.admin") || sender.hasPermission(permission)) return true;
        plugin.send(sender, "no-permission");
        return false;
    }

    private ParticleEffect findEffect(CommandSender sender, String id) {
        ParticleEffect effect = ParticleEffect.fromId(id);
        if (effect == null) plugin.send(sender, "effect-not-found", "%effect%", id);
        return effect;
    }

    private EffectType findType(CommandSender sender, String id) {
        EffectType type = EffectType.fromId(id);
        if (type == null) plugin.send(sender, "trigger-not-found", "%trigger%", id);
        return type;
    }

    private void usage(CommandSender sender, String text) { sender.sendMessage(plugin.color("§cИспользование: " + text)); }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return filter(List.of("always", "join", "quit", "vanish", "death", "set", "give", "remove", "clear", "list", "givegroup", "removegroup", "groups", "preview", "reload", "help"), args[0]);
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2 && Set.of("set", "give", "remove", "clear", "list", "vanish").contains(sub)) {
            if (sub.equals("list") && sender.hasPermission("particleeffects.admin")) return filter(List.of("effects"), args[1]);
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        if ((sub.equals("givegroup") || sub.equals("removegroup")) && args.length == 2) return filter(new ArrayList<>(plugin.getGroupProvider().getKnownGroups()), args[1]);
        if ((sub.equals("set") || sub.equals("give") || sub.equals("givegroup") || sub.equals("removegroup") || sub.equals("preview") || sub.equals("vanish")) && args.length == 3) {
            return filter(Arrays.stream(ParticleEffect.values()).map(ParticleEffect::getId).toList(), args[2]);
        }
        if ((sub.equals("set") || sub.equals("give") || sub.equals("givegroup") || sub.equals("removegroup")) && args.length == 4) return filter(Arrays.stream(EffectType.values()).map(EffectType::getId).toList(), args[3]);
        if (sub.equals("remove") && args.length == 3) return filter(Arrays.stream(ParticleEffect.values()).map(ParticleEffect::getId).toList(), args[2]);
        if (sub.equals("remove") && args.length == 4) return filter(Arrays.stream(EffectType.values()).map(EffectType::getId).toList(), args[3]);
        return Collections.emptyList();
    }

    private List<String> filter(Collection<String> values, String prefix) {
        String p = prefix.toLowerCase(Locale.ROOT);
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(p)).sorted().collect(Collectors.toList());
    }
}
