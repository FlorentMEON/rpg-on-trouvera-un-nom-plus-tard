package com.labyrinthe.model.world;

public class Mur extends Cases {
    @Override public boolean hasCollision() { return true; }
    @Override public char getCode() { return 'm'; }
    @Override public String getDisplayName() { return "Mur"; }
}
