package com.labyrinthe.model.world;

import java.util.List;

/** Point d'apparition d'un PNJ ("npc") ou d'un ennemi ("enemy"). */
public record SpawnPlacement(String kind, String sprite, double x, double y, String name, List<String> lines) {}
