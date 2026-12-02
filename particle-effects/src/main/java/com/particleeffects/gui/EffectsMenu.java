package com.particleeffects.gui;

import com.particleeffects.EffectType;
import com.particleeffects.ParticleEffect;
import com.particleeffects.ParticleEffectsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

/** Friendly Russian-language inventory GUI. */
public final class EffectsMenu implements Listener {
    private static final int PAGE_SIZE = 45;
    private final ParticleEffectsPlugin plugin;
    private final Map<UUID, MenuState> openMenus = new HashMap<>();

    public EffectsMenu(ParticleEffectsPlugin plugin) { this.plugin = plugin; }

    public void openMain(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, color(plugin.getConfig().getString("gui.main-title", "§6§lЭффекты §8| §fВыбери тип")));
        fill(inv, Material.GRAY_STAINED_GLASS_PANE, " ");
        EffectType[] types = EffectType.values();
        int[] slots = {10, 12, 14, 16, 22};
        for (int i = 0; i < types.length; i++) {
            EffectType type = types[i];
            List<String> lore = new ArrayList<>();
            lore.add("§7" + type.getDescription());
            lore.add("");
            lore.add("§fТвой выбор: " + selected(player, type));
            lore.add("");
            lore.add("§eНажми, чтобы настроить");
            if (!player.hasPermission(type.getPermission())) lore.add("§cНедоступно: нет права на этот тип");
            inv.setItem(slots[i], item(type.getIcon(), "§6§l" + type.getTitle(), lore));
        }
        inv.setItem(26, item(Material.BARRIER, "§cЗакрыть меню", List.of("§7Нажми, чтобы закрыть.")));
        player.openInventory(inv);
        openMenus.put(player.getUniqueId(), new MenuState(Menu.MAIN, null, null, 0));
    }

    public void openTypes(Player player) { openMain(player); }

    public void openEffects(Player player, EffectType type, int page) {
        List<ParticleEffect> available = Arrays.stream(ParticleEffect.values())
                .filter(e -> !plugin.getConfig().getBoolean("settings.require-effect-permission", false) || player.hasPermission(e.getPermission()))
                .toList();
        int pages = Math.max(1, (available.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pages - 1));
        Inventory inv = Bukkit.createInventory(null, 54,
                color(plugin.getConfig().getString("gui.select-title", "§6§lЭффекты")) + " §8(" + (page + 1) + "/" + pages + ")");
        fill(inv, Material.BLACK_STAINED_GLASS_PANE, " ");
        int start = page * PAGE_SIZE;
        for (int i = 0; i < PAGE_SIZE && start + i < available.size(); i++) {
            ParticleEffect effect = available.get(start + i);
            String name = plugin.getConfig().getString("effect-names." + effect.getId(), "§e§l" + effect.getDefaultName());
            List<String> lore = new ArrayList<>();
            lore.add("§8Категория: §7" + effect.getCategory());
            lore.add("§7Частицы: §f" + particleLabel(effect));
            lore.add("§7Форма: §f" + effect.getShape().getDisplayName());
            lore.add("§7" + effect.getDescription());
            lore.add("");
            lore.add("§fСейчас: " + selected(player, type, effect));
            lore.add("§aЛКМ — выбрать");
            lore.add("§bПКМ — предпросмотр на 3 секунды");
            inv.setItem(i, item(effect.getIcon(), name, lore));
        }
        inv.setItem(45, item(Material.ARROW, "§e← Назад к типам", List.of("§7Вернуться к выбору триггера.")));
        if (page > 0) inv.setItem(48, item(Material.SPECTRAL_ARROW, "§e← Предыдущая страница", List.of("§7Страница " + page + " из " + pages + ".")));
        inv.setItem(49, item(Material.PAPER, "§6§l" + type.getTitle(), List.of("§7Выбранный тип: §f" + type.getDisplayName(), "§7" + type.getDescription(), "", "§7Эффекты на страницах: §f" + available.size())));
        if (page + 1 < pages) inv.setItem(50, item(Material.SPECTRAL_ARROW, "§eСледующая страница →", List.of("§7Страница " + (page + 2) + " из " + pages + ".")));
        inv.setItem(53, item(Material.BARRIER, "§cЗакрыть меню", List.of("§7Нажми, чтобы закрыть.")));
        player.openInventory(inv);
        openMenus.put(player.getUniqueId(), new MenuState(Menu.EFFECTS, type, null, page));
    }

    private String particleLabel(ParticleEffect effect) {
        return effect.resolve() == null ? "§cне поддерживается на сервере" : "§a" + effect.resolve().name();
    }

    private String selected(Player player, EffectType type) {
        ParticleEffect effect = plugin.getStorage().get(player.getUniqueId(), type);
        return effect == null ? "§7Не выбран" : "§a" + effect.getDefaultName();
    }

    private String selected(Player player, EffectType type, ParticleEffect effect) {
        return plugin.getStorage().get(player.getUniqueId(), type) == effect ? "§aВыбран" : "§7Не выбран";
    }

    private void fill(Inventory inv, Material material, String name) {
        ItemStack pane = item(material, name, Collections.emptyList());
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, pane);
    }

    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(name));
            meta.setLore(lore.stream().map(this::color).toList());
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private String color(String text) { return text == null ? "" : text.replace('&', '§'); }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        MenuState state = openMenus.get(player.getUniqueId());
        if (state == null) return;
        event.setCancelled(true);
        if (event.getClickedInventory() == null || event.getClickedInventory() != event.getView().getTopInventory()) return;
        int slot = event.getSlot();
        if (state.menu == Menu.MAIN) {
            if (slot == 26) { player.closeInventory(); return; }
            int[] slots = {10, 12, 14, 16, 22};
            EffectType[] types = EffectType.values();
            for (int i = 0; i < slots.length; i++) {
                if (slot != slots[i]) continue;
                EffectType type = types[i];
                if (!player.hasPermission(type.getPermission())) {
                    plugin.send(player, "no-access-trigger", "%trigger%", type.getId());
                    return;
                }
                openEffects(player, type, 0);
                return;
            }
            return;
        }
        if (slot == 45) { openMain(player); return; }
        if (slot == 53) { player.closeInventory(); return; }
        if (slot == 48) { openEffects(player, state.type, state.page - 1); return; }
        if (slot == 50) { openEffects(player, state.type, state.page + 1); return; }
        if (slot < 0 || slot >= PAGE_SIZE) return;
        List<ParticleEffect> available = Arrays.stream(ParticleEffect.values())
                .filter(e -> !plugin.getConfig().getBoolean("settings.require-effect-permission", false) || player.hasPermission(e.getPermission()))
                .toList();
        int index = state.page * PAGE_SIZE + slot;
        if (index >= available.size()) return;
        ParticleEffect effect = available.get(index);
        if (event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_RIGHT) {
            plugin.getEngine().preview(player, effect);
            plugin.send(player, "preview-started", "%effect%", effect.getDefaultName());
            return;
        }
        if (plugin.getConfig().getBoolean("settings.require-effect-permission", false) && !player.hasPermission(effect.getPermission())) {
            plugin.send(player, "no-access-effect", "%effect%", effect.getId());
            return;
        }
        plugin.getStorage().set(player.getUniqueId(), state.type, effect);
        plugin.send(player, "effect-set-self", "%effect%", effect.getDefaultName(), "%trigger%", state.type.getDisplayName());
        openEffects(player, state.type, state.page);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        UUID id = player.getUniqueId();
        MenuState closingState = openMenus.get(id);
        // Opening the next GUI fires close for the previous one synchronously; defer cleanup
        // and only remove the state if navigation did not replace it in the meantime.
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (openMenus.get(id) == closingState && player.getOpenInventory().getTopInventory() != event.getInventory()) {
                openMenus.remove(id);
            }
        });
    }

    private enum Menu { MAIN, EFFECTS }
    private record MenuState(Menu menu, EffectType type, String category, int page) { }
}
