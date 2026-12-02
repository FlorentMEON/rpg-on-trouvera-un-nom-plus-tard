package com.labyrinthe.model.objects;

import com.labyrinthe.model.game.Commande;
import com.labyrinthe.model.game.Jeu;
import com.labyrinthe.model.world.Direction;
import java.util.Random;

public abstract class Entity extends GameObject {
    protected double speed;                 // cases / seconde
    protected Direction facing = Direction.DOWN;
    protected boolean moving;
    protected final String spriteId;
    protected final Random rnd = new Random();
    private final double homeX, homeY;
    private int wanderTimer;
    private double wdx, wdy;

    protected Entity(double x, double y, String spriteId, double speed) {
        super(x, y, 0.5, 0.4);
        this.spriteId = spriteId; this.speed = speed; this.homeX = x; this.homeY = y;
    }
    public abstract void evolve(Commande cmd, Jeu jeu);

    public Direction getFacing() { return facing; }
    public boolean isMoving() { return moving; }
    public String getSpriteId() { return spriteId; }
    public void stop() { moving = false; }
    public void faceTowards(double tx, double ty) {
        double dx = tx - x, dy = ty - y;
        facing = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? Direction.RIGHT : Direction.LEFT) : (dy > 0 ? Direction.DOWN : Direction.UP);
    }

    /** Déplacement axe par axe (glissement le long des obstacles). */
    protected boolean tryMove(double dx, double dy, Jeu jeu) {
        boolean m = false;
        if (dx != 0 && !jeu.hasCollision(getHitBoxAt(x + dx, y), this)) { setPosition(x + dx, y); m = true; }
        if (dy != 0 && !jeu.hasCollision(getHitBoxAt(x, y + dy), this)) { setPosition(x, y + dy); m = true; }
        return m;
    }
    protected void moveBy(double dirX, double dirY, double spd, Jeu jeu) {
        double len = Math.hypot(dirX, dirY);
        if (len == 0) { moving = false; return; }
        dirX /= len; dirY /= len;
        moving = tryMove(dirX * spd * Jeu.DT, dirY * spd * Jeu.DT, jeu);
        if (Math.abs(dirX) > Math.abs(dirY)) facing = dirX > 0 ? Direction.RIGHT : Direction.LEFT;
        else facing = dirY > 0 ? Direction.DOWN : Direction.UP;
    }
    /** Errance aléatoire autour du point de départ. */
    protected void wander(Jeu jeu, double radius, double spd) {
        if (--wanderTimer <= 0) {
            wanderTimer = 40 + rnd.nextInt(120);
            if (rnd.nextInt(3) == 0) { wdx = wdy = 0; }
            else {
                double a = rnd.nextDouble() * Math.PI * 2; wdx = Math.cos(a); wdy = Math.sin(a);
                if (Math.hypot(x + wdx - homeX, y + wdy - homeY) > radius) { wdx = homeX - x; wdy = homeY - y; }
            }
        }
        moveBy(wdx, wdy, spd, jeu);
    }
}
