package com.labyrinthe.model.world;

import java.util.List;

/** Registre des types de cases (les cases sont sans état : on partage les instances). */
public final class CaseRegistry {
    private static final List<Cases> ALL = List.of(new Grass(), new Stone(), new Cobble(), new Water(), new Mur(), new Vide());
    private CaseRegistry() {}

    public static List<Cases> all() { return ALL; }
    public static Cases of(Class<? extends Cases> type) {
        for (Cases c : ALL) if (c.getClass() == type) return c;
        throw new IllegalArgumentException(type.getName());
    }
    public static Cases fromCode(char code) {
        for (Cases c : ALL) if (c.getCode() == code) return c;
        return ALL.get(0);
    }
}
