package com.labyrinthe.model.settings;

import com.labyrinthe.model.ObservableModel;

public class SettingsModel extends ObservableModel {
    public static final int RESOLUTIONS = 3, DISTANCES = 3;
    private int resolutionIndex = 0, distanceIndex = 1;

    public void nextResolution() { resolutionIndex = (resolutionIndex + 1) % RESOLUTIONS; notifyViews(); }
    public void nextDistance() { distanceIndex = (distanceIndex + 1) % DISTANCES; notifyViews(); }
    public int getResolutionIndex() { return resolutionIndex; }
    public int getDistanceIndex() { return distanceIndex; }
}
