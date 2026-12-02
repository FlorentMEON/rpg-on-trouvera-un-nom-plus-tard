package com.labyrinthe.view.assets;

import javafx.scene.image.Image;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Chargement (avec cache) des images placées dans le dossier resources. */
public final class AssetCache {
    private static final Map<String, Image> IMAGES = new HashMap<>();
    private static final Map<String, SpriteSheet> SHEETS = new HashMap<>();
    private AssetCache() {}

    /** Retourne null si la ressource n'existe pas. */
    public static Image image(String path) {
        if (IMAGES.containsKey(path)) return IMAGES.get(path);
        Image img = null;
        try (InputStream in = AssetCache.class.getResourceAsStream(path)) {
            if (in != null) img = new Image(in);
        } catch (Exception e) { e.printStackTrace(); }
        IMAGES.put(path, img);
        return img;
    }
    public static Image tile(String id) { return image("/textures/tiles/" + id + ".png"); }

    public static SpriteSheet sprite(String id) {
        return SHEETS.computeIfAbsent(id, k -> {
            Image img = image("/sprites/" + k + ".png");
            if (img == null) img = image("/sprites/hero.png");
            return new SpriteSheet(img);
        });
    }
}
