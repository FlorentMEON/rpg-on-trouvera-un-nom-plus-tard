package com.labyrinthe.model.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Labyrinthe {
    private String name;
    private Cases[][] lab;               // [x][y]
    private final List<PropPlacement> props = new ArrayList<>();
    private final List<SpawnPlacement> spawns = new ArrayList<>();
    private double startX, startY;

    public Labyrinthe(String name, int width, int height) {
        this.name = name;
        lab = new Cases[width][height];
        Cases grass = CaseRegistry.fromCode('g');
        for (Cases[] col : lab) java.util.Arrays.fill(col, grass);
        startX = width / 2.0; startY = height / 2.0;
    }

    public Cases getCase(int x, int y) {
        if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight()) return CaseRegistry.fromCode('v');
        return lab[x][y];
    }
    public void setCase(int x, int y, Cases c) {
        if (x >= 0 && y >= 0 && x < getWidth() && y < getHeight()) lab[x][y] = c;
    }
    public int getWidth() { return lab.length; }
    public int getHeight() { return lab[0].length; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getStartX() { return startX; }
    public double getStartY() { return startY; }
    public void setStart(double x, double y) { startX = x; startY = y; }

    public List<PropPlacement> getProps() { return Collections.unmodifiableList(props); }
    public List<SpawnPlacement> getSpawns() { return spawns; }
    public void addProp(PropPlacement p) { props.add(p); }
    /** Supprime le prop dont le centre est le plus proche du point (dans un rayon d'une case). */
    public boolean removePropNear(double x, double y) {
        PropPlacement best = null; double bd = 1.2;
        for (PropPlacement p : props) {
            double d = Math.hypot(p.x() - x, p.y() - y);
            if (d < bd) { bd = d; best = p; }
        }
        return best != null && props.remove(best);
    }

    /** Ajoute une ligne/colonne d'herbe du côté demandé. */
    public void extend(Direction dir) {
        int w = getWidth(), h = getHeight();
        int nw = w + Math.abs(dir.dx), nh = h + Math.abs(dir.dy);
        int ox = dir == Direction.LEFT ? 1 : 0, oy = dir == Direction.UP ? 1 : 0;
        Cases[][] n = new Cases[nw][nh];
        Cases grass = CaseRegistry.fromCode('g');
        for (Cases[] col : n) java.util.Arrays.fill(col, grass);
        for (int x = 0; x < w; x++) for (int y = 0; y < h; y++) n[x + ox][y + oy] = lab[x][y];
        lab = n;
        if (ox + oy > 0) {
            for (int i = 0; i < props.size(); i++) { PropPlacement p = props.get(i); props.set(i, new PropPlacement(p.propId(), p.x() + ox, p.y() + oy, p.rotation())); }
            for (int i = 0; i < spawns.size(); i++) { SpawnPlacement s = spawns.get(i); spawns.set(i, new SpawnPlacement(s.kind(), s.sprite(), s.x() + ox, s.y() + oy, s.name(), s.lines())); }
            startX += ox; startY += oy;
        }
    }

    @Override
    public Labyrinthe clone() {
        Labyrinthe c = new Labyrinthe(name, getWidth(), getHeight());
        for (int x = 0; x < getWidth(); x++) c.lab[x] = lab[x].clone();
        c.props.addAll(props); c.spawns.addAll(spawns);
        c.startX = startX; c.startY = startY;
        return c;
    }
}
