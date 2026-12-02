package com.labyrinthe.model.game;

/** État des commandes du joueur (rempli par le contrôleur, lu par le modèle). */
public class Commande {
    public boolean haut, bas, gauche, droite, interact;

    /** Retourne vrai une seule fois par appui. */
    public boolean consumeInteract() { boolean r = interact; interact = false; return r; }
    public void reset() { haut = bas = gauche = droite = interact = false; }
}
