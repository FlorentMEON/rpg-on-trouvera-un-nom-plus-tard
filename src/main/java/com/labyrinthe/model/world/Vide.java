package com.labyrinthe.model.world;

public class Vide extends Cases {
    @Override public boolean hasCollision() { return true; }
    @Override public char getCode() { return 'v'; }
    @Override public String getDisplayName() { return "Vide"; }
}
