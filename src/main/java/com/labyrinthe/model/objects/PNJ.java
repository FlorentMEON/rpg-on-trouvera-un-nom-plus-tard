package com.labyrinthe.model.objects;

import com.labyrinthe.model.game.Commande;
import com.labyrinthe.model.game.Dialogue;
import com.labyrinthe.model.game.Jeu;
import java.util.List;

public class PNJ extends Entity implements Interactable {
    private final String name;
    private final List<String> lines;

    public PNJ(double x, double y, String sprite, String name, List<String> lines) {
        super(x, y, sprite, 1.0); this.name = name; this.lines = lines;
    }
    public String getName() { return name; }

    @Override
    public void evolve(Commande cmd, Jeu jeu) { wander(jeu, 2.0, speed); }

    @Override
    public void onInteraction(Jeu jeu, Player player) {
        faceTowards(player.getX(), player.getY());
        jeu.startDialogue(new Dialogue(name, lines));
    }
}
