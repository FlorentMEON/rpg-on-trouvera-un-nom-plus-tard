package com.labyrinthe.model.objects;

import java.util.List;

/** Description d'un type de prop, lue depuis /props/&lt;id&gt;/prop.properties. */
public class PropDefinition {
    private final String id, displayName, modelFile, icon, color;
    private final double hitboxWidth, hitboxDepth, modelScale;
    private final boolean solid;
    private final List<String> interactLines;

    public PropDefinition(String id, String displayName, String modelFile, double hitboxWidth, double hitboxDepth,
                          boolean solid, double modelScale, String icon, String color, List<String> interactLines) {
        this.id = id; this.displayName = displayName; this.modelFile = modelFile;
        this.hitboxWidth = hitboxWidth; this.hitboxDepth = hitboxDepth; this.solid = solid;
        this.modelScale = modelScale; this.icon = icon; this.color = color; this.interactLines = interactLines;
    }
    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getModelFile() { return modelFile; }
    public double getHitboxWidth() { return hitboxWidth; }
    public double getHitboxDepth() { return hitboxDepth; }
    public boolean isSolid() { return solid; }
    public double getModelScale() { return modelScale; }
    public String getIcon() { return icon; }
    public String getColor() { return color; }
    public List<String> getInteractLines() { return interactLines; }
}
