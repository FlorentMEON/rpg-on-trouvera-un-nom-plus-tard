package com.labyrinthe.model.world;

public class Cobble extends Sol {
    @Override public boolean hasCollision() { return false; }
    @Override public char getCode() { return 'c'; }
    @Override public String getDisplayName() { return "Pavé doré"; }
}
