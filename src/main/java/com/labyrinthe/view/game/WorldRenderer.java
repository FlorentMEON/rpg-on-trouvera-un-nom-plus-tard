package com.labyrinthe.view.game;

import com.labyrinthe.model.world.*;
import com.labyrinthe.view.GraphicSettings;
import com.labyrinthe.view.assets.AssetCache;
import com.labyrinthe.view.assets.MeshBuilder;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Construit le sol en 3D. Repère : X = x de la carte, Z = -y de la carte, Y vers le bas (JavaFX),
 * donc le "haut" du monde est -Y. Un seul maillage est créé par texture.
 */
public class WorldRenderer {
    private static final double T = GraphicSettings.TAILLE;
    private static final double WALL_H = 1.1 * T, WATER_DEPTH = 0.14 * T;
    private static final double[][] UV = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};

    public Group render(Labyrinthe laby) {
        Map<String, MeshBuilder> builders = new LinkedHashMap<>();
        for (int x = 0; x < laby.getWidth(); x++) {
            for (int y = 0; y < laby.getHeight(); y++) {
                Cases c = laby.getCase(x, y);
                if (c instanceof Vide) continue;
                double x0 = x * T, x1 = (x + 1) * T, zN = -y * T, zS = -(y + 1) * T;
                if (c instanceof Mur) {
                    MeshBuilder b = builders.computeIfAbsent("mur", k -> new MeshBuilder());
                    top(b, x0, x1, zN, zS, -WALL_H);
                    if (!(laby.getCase(x, y + 1) instanceof Mur)) side(b, x0, zS, x1, zS, -WALL_H, 0, 0, 0, -1);
                    if (!(laby.getCase(x, y - 1) instanceof Mur)) side(b, x0, zN, x1, zN, -WALL_H, 0, 0, 0, 1);
                    if (!(laby.getCase(x - 1, y) instanceof Mur)) side(b, x0, zN, x0, zS, -WALL_H, 0, -1, 0, 0);
                    if (!(laby.getCase(x + 1, y) instanceof Mur)) side(b, x1, zN, x1, zS, -WALL_H, 0, 1, 0, 0);
                } else if (c instanceof Water) {
                    top(builders.computeIfAbsent("water", k -> new MeshBuilder()), x0, x1, zN, zS, WATER_DEPTH);
                    MeshBuilder bank = builders.computeIfAbsent("mur", k -> new MeshBuilder());
                    if (bankAt(laby, x, y - 1)) side(bank, x0, zN, x1, zN, 0, WATER_DEPTH, 0, 0, -1);
                    if (bankAt(laby, x, y + 1)) side(bank, x0, zS, x1, zS, 0, WATER_DEPTH, 0, 0, 1);
                    if (bankAt(laby, x - 1, y)) side(bank, x0, zN, x0, zS, 0, WATER_DEPTH, 1, 0, 0);
                    if (bankAt(laby, x + 1, y)) side(bank, x1, zN, x1, zS, 0, WATER_DEPTH, -1, 0, 0);
                } else {
                    top(builders.computeIfAbsent(c.getId(), k -> new MeshBuilder()), x0, x1, zN, zS, 0);
                }
            }
        }
        Group g = new Group();
        for (var e : builders.entrySet()) {
            MeshView mv = new MeshView(e.getValue().build());
            Image img = AssetCache.tile(e.getKey());
            PhongMaterial m = new PhongMaterial(Color.GRAY);
            if (img != null) { m.setDiffuseColor(Color.WHITE); m.setDiffuseMap(img); }
            mv.setMaterial(m); mv.setCullFace(javafx.scene.shape.CullFace.NONE);
            g.getChildren().add(mv);
        }
        return g;
    }

    private boolean bankAt(Labyrinthe l, int x, int y) {
        Cases c = l.getCase(x, y);
        return !(c instanceof Water) && !(c instanceof Mur) && !(c instanceof Vide);
    }

    /** Face horizontale visible d'en haut (normale = -Y). */
    private void top(MeshBuilder b, double x0, double x1, double zN, double zS, double y) {
        b.quad(new double[][]{{x0, y, zN}, {x1, y, zN}, {x1, y, zS}, {x0, y, zS}}, UV, new double[]{0, -1, 0});
    }
    /** Face verticale entre deux points au sol, de yTop à yBot, visible depuis la direction (ox,oy,oz). */
    private void side(MeshBuilder b, double xa, double za, double xb, double zb, double yTop, double yBot, double ox, double oy, double oz) {
        b.quad(new double[][]{{xa, yTop, za}, {xb, yTop, zb}, {xb, yBot, zb}, {xa, yBot, za}}, UV, new double[]{ox, oy, oz});
    }
}
