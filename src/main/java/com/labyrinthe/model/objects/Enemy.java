package com.labyrinthe.model.objects;

import com.labyrinthe.model.game.Commande;
import com.labyrinthe.model.game.Jeu;

public class Enemy extends Entity {
    private static final double SIGHT = 5.0;
    public Enemy(double x, double y, String sprite) { super(x, y, sprite, 1.7); }

    @Override
    public void evolve(Commande cmd, Jeu jeu) {
        Player p = jeu.getPlayer();
        double d = Math.hypot(p.getX() - x, p.getY() - y);
        if (d < SIGHT) moveBy(p.getX() - x, p.getY() - y, speed, jeu);
        else wander(jeu, 3.0, speed * 0.4);
        if (d < 0.75) p.damage(1);
    }
}
