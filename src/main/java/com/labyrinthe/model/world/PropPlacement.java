package com.labyrinthe.model.world;

/** Position d'un prop dans une carte (rotation en degrés : 0, 90, 180, 270). */
public record PropPlacement(String propId, double x, double y, int rotation) {}
