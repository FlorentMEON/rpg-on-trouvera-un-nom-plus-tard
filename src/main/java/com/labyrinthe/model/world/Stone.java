package com.labyrinthe.model.world;

public class Stone extends Sol {
    @Override public boolean hasCollision() { return false; }
    @Override public char getCode() { return 's'; }
    @Override public String getDisplayName() { return "Pavé gris"; }
}
