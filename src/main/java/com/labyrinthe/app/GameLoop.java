package com.labyrinthe.app;

import com.labyrinthe.model.game.Commande;
import com.labyrinthe.model.game.Jeu;
import javafx.animation.AnimationTimer;

/** Boucle de jeu : logique à pas fixe (60 Hz) + un rendu par image affichée. */
public class GameLoop {
    private final Jeu jeu;
    private final Commande commande;
    private final AnimationTimer timer;

    public GameLoop(Jeu jeu, Commande commande) {
        this.jeu = jeu; this.commande = commande;
        timer = new AnimationTimer() {
            private long last;
            private double acc;
            @Override public void handle(long now) {
                if (last != 0) acc += Math.min((now - last) / 1e9, 0.25);
                last = now;
                while (acc >= Jeu.DT) { jeu.update(commande); acc -= Jeu.DT; }
                jeu.notifyViews();          // rendu : les vues observent le modèle
            }
        };
    }
    public void start() { timer.start(); }
    public void stop() { timer.stop(); }
}
