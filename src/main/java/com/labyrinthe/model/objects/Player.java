package com.labyrinthe.model.objects;

import com.labyrinthe.model.game.Commande;
import com.labyrinthe.model.game.Jeu;

public class Player extends Entity {
    private String pseudo;
    private int pv;
    private final int pvMax = 5;
    private int invulnerable;

    public Player(double x, double y) { super(x, y, "hero", 4.2); pv = pvMax; }

    @Override
    public void evolve(Commande cmd, Jeu jeu) {
        if (invulnerable > 0) invulnerable--;
        double dx = (cmd.droite ? 1 : 0) - (cmd.gauche ? 1 : 0);
        double dy = (cmd.bas ? 1 : 0) - (cmd.haut ? 1 : 0);
        moveBy(dx, dy, speed, jeu);
        if (cmd.consumeInteract()) jeu.tryInteract(this);
    }
    public void damage(int n) { if (invulnerable == 0) { pv -= n; invulnerable = 90; } }
    public boolean isInvulnerable() { return invulnerable > 0; }
    public int getPv() { return pv; }
    public int getPvMax() { return pvMax; }
    public void respawn(double x, double y) { setPosition(x, y); pv = pvMax; invulnerable = 120; }
}
