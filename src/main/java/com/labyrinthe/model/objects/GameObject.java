package com.labyrinthe.model.objects;

import com.labyrinthe.model.world.HitBox;

/** Objet du monde. (x, y) = position au sol (en cases), hitbox centrée sur ce point. */
public abstract class GameObject {
    protected double x, y;
    protected HitBox hitbox;

    protected GameObject(double x, double y, double hbWidth, double hbHeight) {
        this.x = x; this.y = y;
        this.hitbox = new HitBox(x - hbWidth / 2, y - hbHeight / 2, hbWidth, hbHeight);
    }
    public double getX() { return x; }
    public double getY() { return y; }
    public void setPosition(double x, double y) {
        this.x = x; this.y = y;
        hitbox.moveTo(x - hitbox.getWidth() / 2, y - hitbox.getHeight() / 2);
    }
    public HitBox getHitBox() { return hitbox; }
    public HitBox getHitBoxAt(double nextX, double nextY) {
        return new HitBox(nextX - hitbox.getWidth() / 2, nextY - hitbox.getHeight() / 2, hitbox.getWidth(), hitbox.getHeight());
    }
}
