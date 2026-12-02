package com.labyrinthe.model.world;

public class Sol extends Cases {
    @Override public boolean hasCollision() { return false; }
    @Override public char getCode() { return '.'; }
    @Override public String getDisplayName() { return "Sol"; }
}
