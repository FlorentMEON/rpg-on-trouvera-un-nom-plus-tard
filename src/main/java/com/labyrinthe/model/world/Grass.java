package com.labyrinthe.model.world;

public class Grass extends Sol {
    @Override public boolean hasCollision() { return false; }
    @Override public char getCode() { return 'g'; }
    @Override public String getDisplayName() { return "Herbe"; }
}
