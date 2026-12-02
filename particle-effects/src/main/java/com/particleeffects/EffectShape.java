package com.particleeffects;

/**
 * Форма, в которой спавнятся частицы.
 */
public enum EffectShape {
    AURA("Аура", "Случайные частицы вокруг игрока"),
    CIRCLE("Кольцо", "Кольцо на земле вокруг игрока"),
    SPIRAL("Спираль", "Спираль, поднимающаяся вверх"),
    HELIX("Двойная спираль", "Две спирали вокруг игрока"),
    ORBIT("Орбита", "Частицы кружат по орбите"),
    RAIN("Дождь сверху", "Частицы падают сверху на игрока"),
    COLUMN("Столб", "Столб частиц вверх"),
    BURST("Взрыв", "Взрыв из центра игрока"),
    TRAIL("След", "След позади игрока при движении"),
    WAVE("Волна", "Волна вокруг игрока");

    private final String displayName;
    private final String description;

    EffectShape(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}
