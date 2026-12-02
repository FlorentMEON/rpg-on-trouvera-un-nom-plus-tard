package com.labyrinthe.model.objects;

import com.labyrinthe.model.game.Jeu;

/** Tout ce avec quoi le joueur peut interagir (touche E). */
public interface Interactable {
    void onInteraction(Jeu jeu, Player player);
}
