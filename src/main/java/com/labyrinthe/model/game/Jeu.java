package com.labyrinthe.model.game;

import com.labyrinthe.model.ObservableModel;
import com.labyrinthe.model.objects.*;
import com.labyrinthe.model.persistence.PropCatalog;
import com.labyrinthe.model.world.*;
import java.util.ArrayList;
import java.util.List;

public class Jeu extends ObservableModel {
    public static final double DT = 1.0 / 60.0;   // pas de simulation fixe

    private final Labyrinthe laby;
    private final Player player;
    private final List<Entity> entities = new ArrayList<>();
    private final List<Prop> props = new ArrayList<>();
    private boolean isPaused;
    private Dialogue dialogue;

    public Jeu(Labyrinthe laby) {
        this.laby = laby;
        this.player = new Player(laby.getStartX(), laby.getStartY());
        for (PropPlacement p : laby.getProps()) {
            PropDefinition def = PropCatalog.get(p.propId());
            if (def != null) props.add(new Prop(def, p.x(), p.y(), p.rotation()));
        }
        for (SpawnPlacement s : laby.getSpawns()) {
            if (s.kind().equals("npc")) entities.add(new PNJ(s.x(), s.y(), s.sprite(), s.name(), s.lines()));
            else entities.add(new Enemy(s.x(), s.y(), s.sprite()));
        }
    }

    public void update(Commande c) {
        if (isPaused) return;
        if (dialogue != null) {
            dialogue.tick();
            if (c.consumeInteract() && !dialogue.advance()) dialogue = null;
            return;
        }
        player.evolve(c, this);
        for (Entity e : entities) e.evolve(c, this);
        if (player.getPv() <= 0) player.respawn(laby.getStartX(), laby.getStartY());
    }

    public boolean hasCollision(HitBox hb, Entity ignore) {
        int x0 = (int) Math.floor(hb.getX()), x1 = (int) Math.floor(hb.getX() + hb.getWidth());
        int y0 = (int) Math.floor(hb.getY()), y1 = (int) Math.floor(hb.getY() + hb.getHeight());
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) if (laby.getCase(x, y).hasCollision()) return true;
        for (Prop p : props) if (p.isSolid() && hb.intersects(p.getHitBox())) return true;
        for (Entity e : getAllEntities()) if (e != ignore && hb.intersects(e.getHitBox())) return true;
        return false;
    }

    /** Objet interactif devant le joueur (ou null). */
    public Interactable findInteractable(Player p) {
        double tx = p.getX() + p.getFacing().dx * 0.55, ty = p.getY() + p.getFacing().dy * 0.55;
        Interactable best = null; double bd = 0.55;
        for (Prop pr : props) {
            if (!pr.isInteractive()) continue;
            double d = pr.getHitBox().distanceTo(tx, ty);
            if (d < bd) { bd = d; best = pr; }
        }
        for (Entity e : entities) {
            if (!(e instanceof Interactable i)) continue;
            double d = e.getHitBox().distanceTo(tx, ty);
            if (d < bd) { bd = d; best = i; }
        }
        return best;
    }
    public void tryInteract(Player p) {
        Interactable i = findInteractable(p);
        if (i != null) i.onInteraction(this, p);
    }
    public void startDialogue(Dialogue d) {
        dialogue = d;
        for (Entity e : getAllEntities()) e.stop();
    }

    public void togglePause() { isPaused = !isPaused; notifyViews(); }
    public boolean isPaused() { return isPaused; }
    public Dialogue getDialogue() { return dialogue; }
    public Labyrinthe getLaby() { return laby; }
    public Player getPlayer() { return player; }
    public List<Prop> getProps() { return props; }
    public List<Entity> getEntities() { return entities; }
    public List<Entity> getAllEntities() {
        List<Entity> all = new ArrayList<>(entities); all.add(player); return all;
    }
}
