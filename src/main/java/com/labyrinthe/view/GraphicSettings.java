package com.labyrinthe.view;

import com.labyrinthe.model.settings.SettingsModel;

public final class GraphicSettings {
    private GraphicSettings() {}
    /** Taille d'une case dans le monde 3D JavaFX. */
    public static final int TAILLE = 160;
    /** Distance de la caméra (en cases). */
    public static final double[] DISTANCE_VUE = {12, 16, 22};
    public static final int[][] RESOLUTION = {{1280, 720}, {1600, 900}, {1920, 1080}};
    /** Inclinaison de la caméra (degrés par rapport à l'horizontale). */
    public static final double TILT = 50;
    /** À passer à true si les faces des modèles apparaissent "à l'envers". */
    public static final boolean FLIP_WINDING = false;

    public static final SettingsModel SETTINGS = new SettingsModel();
    public static double viewDistance() { return DISTANCE_VUE[SETTINGS.getDistanceIndex()]; }
    public static int[] resolution() { return RESOLUTION[SETTINGS.getResolutionIndex()]; }
}
