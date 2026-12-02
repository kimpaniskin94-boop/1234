package com.particleeffects;

import org.bukkit.Material;
import org.bukkit.Particle;

/**
 * Все эффекты плагина. Каждый эффект — это ванильная частица Minecraft 1.21.11.
 * particleNames — список алиасов имени частицы (разные версии Bukkit называли их по-разному),
 * резолвится в Particle через {@link #resolve()}.
 */
public enum ParticleEffect {

    // ---------- ОГОНЬ И ДЫМ ----------
    FLAME("flame", "Огненная аура", Material.FIRE_CHARGE,
            "FLAME", EffectShape.SPIRAL, "Огонь", "Классическое пламя вокруг игрока. Тёплый и заметный эффект.",
            2, 0),

    SOUL_FIRE("soul_fire", "Душевный огонь", Material.SOUL_TORCH,
            "SOUL_FIRE_FLAME", EffectShape.SPIRAL, "Огонь и дым", "Голубое пламя душ. Подходит для vanish и тёмных тем.",
            2, 0),

    SMOKE("smoke", "Дым", Material.CAMPFIRE,
            "SMOKE_LARGE", "LARGE_SMOKE", EffectShape.AURA, "Огонь и дым", "Серый дым, поднимающийся от игрока.",
            3, 0),

    CAMPFIRE_SMOKE("campfire_smoke", "Костровый дым", Material.CAMPFIRE,
            "CAMPFIRE_COSY_SMOKE", EffectShape.COLUMN, "Огонь и дым", "Мягкий дым костра, уходит вверх столбом.",
            2, 0),

    LAVA("lava", "Лава", Material.LAVA_BUCKET,
            "LAVA", EffectShape.BURST, "Огонь и дым", "Искристые капли лавы вокруг игрока.",
            2, 0),

    DRIP_LAVA("drip_lava", "Капли лавы", Material.LAVA_BUCKET,
            "DRIP_LAVA", EffectShape.RAIN, "Огонь и дым", "Капающая лава сверху.",
            2, 0),

    DRAGON("dragon", "Дыхание дракона", Material.DRAGON_EGG,
            "DRAGON_BREATH", EffectShape.BURST, "Огонь и дым", "Фиолетовое дыхание дракона. Эффектно для админов.",
            3, 0),

    // ---------- ПРИРОДА ----------
    SNOW("snow", "Снежинки", Material.SNOWBALL,
            "SNOWFLAKE", EffectShape.RAIN, "Природа", "Лёгкие снежинки падают на игрока.",
            2, 0),

    RAIN("rain", "Дождь", Material.WATER_BUCKET,
            "RAIN_DROP", "WATER_DROP", EffectShape.RAIN, "Природа", "Капли дождя над игроком.",
            2, 0),

    SPLASH("splash", "Всплеск воды", Material.WATER_BUCKET,
            "SPLASH", "WATER_SPLASH", EffectShape.BURST, "Природа", "Брызги воды во все стороны.",
            2, 0),

    DRIP_WATER("drip_water", "Капли воды", Material.WATER_BUCKET,
            "DRIP_WATER", EffectShape.RAIN, "Природа", "Капающая вода сверху.",
            2, 0),

    LEAVES("leaves", "Листья", Material.OAK_LEAVES,
            "FALLING_LEAVES", EffectShape.RAIN, "Природа", "Падающие листья вокруг игрока.",
            2, 0),

    CHERRY("cherry", "Цветы сакуры", Material.CHERRY_LEAVES,
            "CHERRY_LEAVES", EffectShape.RAIN, "Природа", "Розовые лепестки сакуры.",
            2, 0),

    // ---------- МАГИЯ ----------
    ENCHANT("enchant", "Магия", Material.ENCHANTED_BOOK,
            "ENCHANTMENT_TABLE", "ENCHANTMENT", EffectShape.ORBIT, "Магия", "Зачаровывающие символы кружат вокруг.",
            2, 0),

    PORTAL("portal", "Портал", Material.OBSIDIAN,
            "PORTAL", EffectShape.ORBIT, "Магия", "Фиолетовые частицы портала. Загадочно и красиво.",
            2, 0),

    END_ROD("end_rod", "Звёзды", Material.NETHER_STAR,
            "END_ROD", EffectShape.SPIRAL, "Магия", "Сверкающие звёзды, поднимающиеся спиралью.",
            2, 0),

    WITCH("witch", "Ведьма", Material.BREWING_STAND,
            "WITCH", EffectShape.AURA, "Магия", "Фиолетовые зелья ведьмы вокруг игрока.",
            2, 0),

    SOUL("soul", "Душа", Material.SOUL_SAND,
            "SOUL", EffectShape.AURA, "Магия", "Души, парящие вокруг игрока.",
            2, 0),

    SCULK("sculk", "Скалк", Material.SCULK,
            "SCULK_CHARGE_POP", EffectShape.AURA, "Магия", "Тёмная энергия скалка.",
            2, 0),

    ELDER_GUARDIAN("elder_guardian", "Хранитель", Material.PRISMARINE_SHARD,
            "ELDER_GUARDIAN", EffectShape.ORBIT, "Магия", "Эффект древнего стража.",
            2, 0),

    MOB_APPEARANCE("mob_appearance", "Появление моба", Material.SPAWNER,
            "MOB_APPEARANCE", EffectShape.BURST, "Магия", "Эффект появления моба — отлично для входа на сервер.",
            3, 0),

    // ---------- ЭМОЦИИ ----------
    HEART("heart", "Сердца", Material.REDSTONE,
            "HEART", EffectShape.AURA, "Эмоции", "Сердца вокруг игрока. Добрый и милый эффект.",
            2, 0),

    HAPPY("happy", "Счастье / Ангел", Material.FEATHER,
            "HAPPY_VILLAGER", "VILLAGER_HAPPY", EffectShape.AURA, "Эмоции", "Зелёные искры счастья. Лёгкий ангельский эффект.",
            2, 0),

    ANGRY("angry", "Злость", Material.ROTTEN_FLESH,
            "ANGRY_VILLAGER", "VILLAGER_ANGRY", EffectShape.AURA, "Эмоции", "Сердитые частицы. Для строгих админов.",
            2, 0),

    NOTE("note", "Музыка", Material.NOTE_BLOCK,
            "NOTE", EffectShape.SPIRAL, "Эмоции", "Музыкальные ноты поднимаются вверх.",
            2, 0),

    TOTEM("totem", "Тотем", Material.TOTEM_OF_UNDYING,
            "TOTEM_OF_UNDYING", "TOTEM", EffectShape.BURST, "Эмоции", "Золотой эффект тотема. Отлично для смерти/воскрешения.",
            3, 0),

    // ---------- ЭФФЕКТЫ / СТИЛЬ ----------
    ELECTRIC("electric", "Молния / Искра", Material.LIGHTNING_ROD,
            "ELECTRIC_SPARK", EffectShape.AURA, "Эффекты", "Электрические искры вокруг игрока.",
            2, 0),

    SLIME("slime", "Слизь", Material.SLIME_BALL,
            "SLIME", EffectShape.BURST, "Эффекты", "Зелёная слизь. Весёлый эффект.",
            2, 0),

    REDSTONE("redstone", "Красный камень", Material.REDSTONE,
            "DUST", "REDSTONE", EffectShape.CIRCLE, "Эффекты", "Красные частицы кольцом на земле.",
            2, 0xFF0000),

    RAINBOW("rainbow", "Радуга", Material.REDSTONE,
            "DUST", "REDSTONE", EffectShape.CIRCLE, "Эффекты", "Радужное кольцо на земле. Самый яркий эффект для создателей!",
            3, -1), // -1 = радуга (цвет меняется)

    TRAIL("trail", "След", Material.LEAD,
            "END_ROD", EffectShape.TRAIL, "Эффекты", "Светящийся след позади игрока при движении.",
            1, 0x55FFFF),

    GLOW("glow", "Свечение", Material.GLOWSTONE,
            "GLOW", EffectShape.AURA, "Эффекты", "Мягкое свечение вокруг игрока.",
            2, 0),

    DUST("dust", "Пыль", Material.GLOWSTONE_DUST,
            "DUST", "REDSTONE", EffectShape.AURA, "Эффекты", "Золотая пыль вокруг игрока.",
            2, 0xFFAA00),

    BUBBLE("bubble", "Пузыри", Material.GLASS_BOTTLE,
            "BUBBLE_COLUMN_UP", EffectShape.COLUMN, "Эффекты", "Пузыри поднимаются вверх.",
            2, 0),

    INK("ink", "Чернила", Material.INK_SAC,
            "INK", "SQUID_INK", EffectShape.BURST, "Эффекты", "Чёрные чернила во все стороны.",
            2, 0),

    SWEEP("sweep", "Взмах", Material.IRON_SWORD,
            "SWEEP_ATTACK", EffectShape.BURST, "Эффекты", "Эффект взмаха меча.",
            2, 0),

    CRIT("crit", "Крит", Material.IRON_SWORD,
            "CRIT", EffectShape.BURST, "Эффекты", "Критический удар — частицы разлетаются.",
            2, 0),

    DAMAGE("damage", "Урон", Material.BOW,
            "DAMAGE_INDICATOR", EffectShape.BURST, "Эффекты", "Индикатор урона вокруг игрока.",
            2, 0),

    FLASH("flash", "Вспышка", Material.GLOWSTONE,
            "FLASH", EffectShape.BURST, "Эффекты", "Яркая вспышка. Мощно для входа/выхода.",
            3, 0),

    VIBRATION("vibration", "Вибрация", Material.SCULK_SENSOR,
            "END_ROD", EffectShape.WAVE, "Эффекты", "Волны вибрации вокруг игрока.",
            2, 0),

    FISHING("fishing", "Рыбалка", Material.FISHING_ROD,
            "FISHING", EffectShape.AURA, "Эффекты", "Брызги рыбалки вокруг игрока.",
            2, 0);

    private final String id;
    private final String defaultName;
    private final Material icon;
    private final String[] particleNames;
    private final EffectShape shape;
    private final String category;
    private final String description;
    private final int count;
    private final int color; // 0 = без цвета, -1 = радуга, иначе RGB

    ParticleEffect(String id, String defaultName, Material icon,
                   String p1, EffectShape shape, String category, String description,
                   int count, int color) {
        this(id, defaultName, icon, new String[]{p1}, shape, category, description, count, color);
    }

    ParticleEffect(String id, String defaultName, Material icon,
                   String p1, String p2, EffectShape shape, String category, String description,
                   int count, int color) {
        this(id, defaultName, icon, new String[]{p1, p2}, shape, category, description, count, color);
    }

    ParticleEffect(String id, String defaultName, Material icon,
                   String[] particleNames, EffectShape shape, String category, String description,
                   int count, int color) {
        this.id = id;
        this.defaultName = defaultName;
        this.icon = icon;
        this.particleNames = particleNames;
        this.shape = shape;
        this.category = category;
        this.description = description;
        this.count = count;
        this.color = color;
    }

    public String getId() { return id; }
    public String getDefaultName() { return defaultName; }
    public Material getIcon() { return icon; }
    public EffectShape getShape() { return shape; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public int getCount() { return count; }
    public int getColor() { return color; }
    public String getPermission() { return "particleeffects.effect." + id; }

    /** Резолвит Particle по алиасам (разные версии Bukkit называли частицы по-разному). */
    public Particle resolve() {
        for (String name : particleNames) {
            try {
                return Particle.valueOf(name);
            } catch (IllegalArgumentException ignored) {
                // пробуем следующий алиас
            }
        }
        return null;
    }

    public static ParticleEffect fromId(String s) {
        if (s == null) return null;
        String v = s.trim().toLowerCase();
        for (ParticleEffect e : values()) {
            if (e.id.equals(v)) return e;
        }
        // алиасы для удобства
        switch (v) {
            case "fire" -> { return FLAME; }
            case "soulfire", "soul-flame" -> { return SOUL_FIRE; }
            case "campfire", "campfire-smoke" -> { return CAMPFIRE_SMOKE; }
            case "hearts", "love" -> { return HEART; }
            case "angel", "happy_villager" -> { return HAPPY; }
            case "stars", "star", "endrod" -> { return END_ROD; }
            case "magic", "enchant_table" -> { return ENCHANT; }
            case "lightning", "spark", "electric_spark" -> { return ELECTRIC; }
            case "music", "notes" -> { return NOTE; }
            case "leaves_fall", "falling_leaves" -> { return LEAVES; }
            case "sakura", "cherry_leaves" -> { return CHERRY; }
            case "dust_color" -> { return DUST; }
            case "bubbles" -> { return BUBBLE; }
            case "squid_ink", "glow_squid_ink" -> { return INK; }
            case "driplava", "drip-lava" -> { return DRIP_LAVA; }
            case "dripwater", "drip-water" -> { return DRIP_WATER; }
            case "guardian", "elder-guardian" -> { return ELDER_GUARDIAN; }
            case "mobappearance", "mob-appearance" -> { return MOB_APPEARANCE; }
            default -> { return null; }
        }
    }

    public static String allIds() {
        StringBuilder sb = new StringBuilder();
        for (ParticleEffect e : values()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.id);
        }
        return sb.toString();
    }
}
