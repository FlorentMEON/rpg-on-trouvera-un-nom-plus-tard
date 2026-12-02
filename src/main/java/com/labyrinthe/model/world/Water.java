package com.labyrinthe.model.world;

public class Water extends Cases {
    @Override public boolean hasCollision() { return true; }
    @Override public char getCode() { return 'w'; }
    @Override public String getDisplayName() { return "Eau"; }
}
