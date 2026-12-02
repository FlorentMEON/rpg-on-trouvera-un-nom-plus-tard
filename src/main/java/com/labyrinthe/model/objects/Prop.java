package com.labyrinthe.model.objects;

import com.labyrinthe.model.game.Dialogue;
import com.labyrinthe.model.game.Jeu;

/** Décor 3D. Son comportement est piloté par sa PropDefinition (ajout facile via les ressources). */
public class Prop extends GameObject implements Interactable {
    private final PropDefinition def;
    private final int rotation;

    public Prop(PropDefinition def, double x, double y, int rotation) {
        super(x, y, swap(rotation) ? def.getHitboxDepth() : def.getHitboxWidth(),
                    swap(rotation) ? def.getHitboxWidth() : def.getHitboxDepth());
        this.def = def; this.rotation = rotation;
    }
    private static boolean swap(int rot) { return Math.floorMod(rot, 180) == 90; }

    public PropDefinition getDefinition() { return def; }
    public String getType() { return def.getId(); }
    public int getRotation() { return rotation; }
    public boolean isSolid() { return def.isSolid(); }
    public boolean isInteractive() { return !def.getInteractLines().isEmpty(); }

    @Override
    public void onInteraction(Jeu jeu, Player player) {
        if (isInteractive()) jeu.startDialogue(new Dialogue(def.getDisplayName(), def.getInteractLines()));
    }
}
