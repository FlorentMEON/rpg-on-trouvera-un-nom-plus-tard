package com.labyrinthe.view.assets;

import com.labyrinthe.model.world.Direction;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;

/** Planche de sprites : 3 colonnes (pas gauche, repos, pas droit) x 4 lignes (bas, gauche, droite, haut). */
public class SpriteSheet {
    public static final int COLS = 3, ROWS = 4;
    private final Image image;
    private final double frameW, frameH;

    public SpriteSheet(Image image) {
        this.image = image; this.frameW = image.getWidth() / COLS; this.frameH = image.getHeight() / ROWS;
    }
    public Image getImage() { return image; }
    public double getFrameWidth() { return frameW; }
    public double getFrameHeight() { return frameH; }
    public Rectangle2D frame(Direction d, int col) {
        int row = switch (d) { case DOWN -> 0; case LEFT -> 1; case RIGHT -> 2; case UP -> 3; };
        return new Rectangle2D(col * frameW, row * frameH, frameW, frameH);
    }
}
