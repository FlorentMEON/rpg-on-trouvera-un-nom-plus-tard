package com.labyrinthe.model.world;

public class HitBox {
    private double x, y, width, height;
    public HitBox(double x, double y, double width, double height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public void moveTo(double x, double y) { this.x = x; this.y = y; }

    public boolean intersects(HitBox o) {
        return x < o.x + o.width && x + width > o.x && y < o.y + o.height && y + height > o.y;
    }
    /** Distance entre un point et le rectangle (0 si le point est dedans). */
    public double distanceTo(double px, double py) {
        double dx = Math.max(Math.max(x - px, 0), px - (x + width));
        double dy = Math.max(Math.max(y - py, 0), py - (y + height));
        return Math.hypot(dx, dy);
    }
}
