package com.labyrinthe.view.game;

import com.labyrinthe.model.objects.Entity;
import com.labyrinthe.view.GraphicSettings;
import com.labyrinthe.view.assets.AssetCache;
import com.labyrinthe.view.assets.SpriteSheet;
import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

/** Représentation 2D (sprite "billboard" incliné vers la caméra) d'une entité dans le monde 3D. */
public class SpriteView {
    private static final double T = GraphicSettings.TAILLE;
    private static final int[] WALK = {0, 1, 2, 1};

    private final Entity entity;
    private final SpriteSheet sheet;
    private final ImageView image;
    private final Group sprite = new Group();
    private final Ellipse shadow;
    private final Translate spritePos = new Translate(), shadowPos = new Translate();

    public SpriteView(Entity e) {
        this.entity = e;
        this.sheet = AssetCache.sprite(e.getSpriteId());
        double h = 1.15 * T, w = h * sheet.getFrameWidth() / sheet.getFrameHeight();
        image = new ImageView(sheet.getImage());
        image.setSmooth(false);
        image.setFitWidth(w); image.setFitHeight(h);
        image.setTranslateX(-w / 2); image.setTranslateY(-h);
        sprite.getChildren().add(image);
        sprite.getTransforms().addAll(spritePos, new Rotate(-GraphicSettings.TILT, Rotate.X_AXIS));

        shadow = new Ellipse(0.28 * T, 0.28 * T * 0.55);
        shadow.setFill(Color.rgb(0, 0, 0, 0.30));
        shadow.getTransforms().addAll(shadowPos, new Rotate(90, new Point3D(1, 0, 0)));
    }

    public Group getSprite() { return sprite; }
    public Ellipse getShadow() { return shadow; }
    public Entity getEntity() { return entity; }

    public void update(long frame) {
        double px = entity.getX() * T, pz = -entity.getY() * T;
        spritePos.setX(px); spritePos.setZ(pz);
        shadowPos.setX(px); shadowPos.setZ(pz); shadowPos.setY(-1);
        int col = entity.isMoving() ? WALK[(int) ((frame / 8) % 4)] : 1;
        image.setViewport(sheet.frame(entity.getFacing(), col));
    }
}
