package com.labyrinthe.model.world;

/** Une case de la carte (logique pure, aucune notion d'affichage). */
public abstract class Cases {
    public abstract boolean hasCollision();
    /** Caractère utilisé dans les fichiers de carte. */
    public abstract char getCode();
    public abstract String getDisplayName();
    /** Identifiant utilisé par la vue pour retrouver la texture /textures/tiles/&lt;id&gt;.png */
    public String getId() { return getClass().getSimpleName().toLowerCase(); }
}
