package com.particleeffects;

import org.bukkit.Material;

/**
 * Тип (триггер) срабатывания эффекта — "когда" эффект показывается.
 */
public enum EffectType {

    ALWAYS("always", "Постоянный", Material.BEACON,
            "Эффект всегда с тобой",
            "Частицы кружат вокруг тебя постоянно, пока ты на сервере.",
            "particleeffects.trigger.always"),

    JOIN("join", "При входе", Material.EMERALD,
            "Эффект при входе на сервер",
            "Взрыв частиц в момент, когда ты заходишь на сервер.",
            "particleeffects.trigger.join"),

    QUIT("quit", "При выходе", Material.RED_BED,
            "Эффект при выходе с сервера",
            "Взрыв частиц в момент, когда ты выходишь с сервера. Видят остальные игроки.",
            "particleeffects.trigger.quit"),

    VANISH("vanish", "При vanish", Material.ENDER_EYE,
            "Эффект при входе в vanish",
            "Срабатывает, когда ты уходишь в режим vanish (Essentials / SuperVanish / PremiumVanish).",
            "particleeffects.trigger.vanish"),

    DEATH("death", "При смерти", Material.SKELETON_SKULL,
            "Эффект при смерти",
            "Взрыв частиц в момент смерти. Видят игроки рядом.",
            "particleeffects.trigger.death");

    private final String id;
    private final String displayName;
    private final Material icon;
    private final String title;
    private final String description;
    private final String permission;

    EffectType(String id, String displayName, Material icon, String title, String description, String permission) {
        this.id = id;
        this.displayName = displayName;
        this.icon = icon;
        this.title = title;
        this.description = description;
        this.permission = permission;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Material getIcon() { return icon; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPermission() { return permission; }

    public static EffectType fromId(String s) {
        if (s == null) return null;
        String v = s.trim().toLowerCase();
        for (EffectType t : values()) {
            if (t.id.equals(v)) return t;
        }
        // алиасы
        switch (v) {
            case "permanent", "always-on", "постоянный" -> { return ALWAYS; }
            case "enter", "login", "вход" -> { return JOIN; }
            case "leave", "logout", "выход" -> { return QUIT; }
            case "invisible", "hide" -> { return VANISH; }
            case "die", "kill", "смерть" -> { return DEATH; }
            default -> { return null; }
        }
    }
}
