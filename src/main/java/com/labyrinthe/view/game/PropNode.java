package com.labyrinthe.view.game;

import com.labyrinthe.model.objects.Prop;
import com.labyrinthe.model.objects.PropDefinition;
import com.labyrinthe.view.GraphicSettings;
import com.labyrinthe.view.assets.ObjLoader;
import javafx.scene.Group;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

/** Fabrique le noeud 3D d'un Prop à partir de son modèle .obj. */
public final class PropNode {
    private PropNode() {}
    public static Group create(Prop p) {
        PropDefinition d = p.getDefinition();
        Group g = ObjLoader.instantiate("/props/" + d.getId() + "/", d.getModelFile(), d.getModelScale());
        double T = GraphicSettings.TAILLE;
        g.getTransforms().addAll(new Translate(p.getX() * T, 0, -p.getY() * T), new Rotate(p.getRotation(), Rotate.Y_AXIS));
        return g;
    }
}
