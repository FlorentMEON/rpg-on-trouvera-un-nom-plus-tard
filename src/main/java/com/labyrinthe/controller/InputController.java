package com.labyrinthe.controller;

import com.labyrinthe.model.game.Commande;
import com.labyrinthe.model.game.Jeu;
import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/** Clavier -> Commande (ZQSD / WASD / flèches, E / Espace / Entrée pour interagir, Échap pour la pause). */
public class InputController implements EventHandler<KeyEvent> {
    private final Commande commande;
    private final Jeu jeu;

    public InputController(Commande commande, Jeu jeu) { this.commande = commande; this.jeu = jeu; }

    @Override
    public void handle(KeyEvent event) {
        boolean down = event.getEventType() == KeyEvent.KEY_PRESSED;
        if (!down && event.getEventType() != KeyEvent.KEY_RELEASED) return;
        KeyCode k = event.getCode();
        switch (k) {
            case Z, W, UP -> commande.haut = down;
            case S, DOWN -> commande.bas = down;
            case Q, A, LEFT -> commande.gauche = down;
            case D, RIGHT -> commande.droite = down;
            case E, SPACE, ENTER -> { if (down && !event.isShortcutDown()) commande.interact = true; }
            case ESCAPE -> { if (down) { commande.reset(); jeu.togglePause(); } }
            default -> { }
        }
        event.consume();
    }
}
