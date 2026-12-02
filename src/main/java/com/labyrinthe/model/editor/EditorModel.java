package com.labyrinthe.model.editor;

import com.labyrinthe.model.ObservableModel;
import com.labyrinthe.model.persistence.LabyLoader;
import com.labyrinthe.model.world.*;
import java.util.ArrayList;
import java.util.List;

public class EditorModel extends ObservableModel {
    private static final int MAX_HISTORY = 40;

    private final List<Labyrinthe> labys;
    private Labyrinthe labyBase;
    private final List<Labyrinthe> history = new ArrayList<>();
    private int historyIndex;
    private boolean dirty;
    private Class<? extends Cases> selectedCaseType = Grass.class;
    private String selectedPropId;
    private int propRotation;
    private EditorTool tool = EditorTool.TILE;
    private String message = "";

    public EditorModel(List<Labyrinthe> labys) {
        this.labys = labys;
        selectMap(0);
    }

    // ---------- sélection
    public void selectMap(int i) {
        labyBase = labys.get(Math.max(0, Math.min(i, labys.size() - 1)));
        history.clear(); history.add(labyBase.clone()); historyIndex = 0; dirty = false;
        notifyViews();
    }
    public void selectCase(Class<? extends Cases> t) { selectedCaseType = t; tool = EditorTool.TILE; notifyViews(); }
    public void selectProp(String id) { selectedPropId = id; tool = EditorTool.PROP; notifyViews(); }
    public void setTool(EditorTool t) { tool = t; notifyViews(); }
    public void rotateProp() { propRotation = (propRotation + 90) % 360; notifyViews(); }

    // ---------- édition (appeler commit() à la fin d'un geste)
    public void placeCase(int x, int y) {
        Cases c = CaseRegistry.of(selectedCaseType);
        if (labyBase.getCase(x, y) == c || x < 0 || y < 0 || x >= labyBase.getWidth() || y >= labyBase.getHeight()) return;
        labyBase.setCase(x, y, c); dirty = true; notifyViews();
    }
    public void placeProp(double x, double y) {
        if (selectedPropId == null) return;
        labyBase.addProp(new PropPlacement(selectedPropId, x, y, propRotation)); dirty = true; notifyViews();
    }
    public void eraseProp(double x, double y) { if (labyBase.removePropNear(x, y)) { dirty = true; notifyViews(); } }
    public void setStart(double x, double y) { labyBase.setStart(x, y); dirty = true; notifyViews(); }
    public void extendMap(Direction dir) { labyBase.extend(dir); dirty = true; commit(); }

    /** Enregistre un point de restauration si quelque chose a changé. */
    public void commit() {
        if (!dirty) return;
        dirty = false;
        while (history.size() > historyIndex + 1) history.remove(history.size() - 1);
        history.add(labyBase.clone());
        if (history.size() > MAX_HISTORY) history.remove(0);
        historyIndex = history.size() - 1;
        notifyViews();
    }
    public void undo() { if (historyIndex > 0) restore(--historyIndex); }
    public void redo() { if (historyIndex < history.size() - 1) restore(++historyIndex); }
    private void restore(int i) {
        Labyrinthe copy = history.get(i).clone();
        labys.set(labys.indexOf(labyBase), copy);
        labyBase = copy; notifyViews();
    }

    // ---------- cartes
    public void newMap(int w, int h) {
        Labyrinthe l = new Labyrinthe("Carte " + (labys.size() + 1), w, h);
        labys.add(l); selectMap(labys.size() - 1);
    }
    public void saveMaps() { LabyLoader.saveLabys(labys); message = "Sauvegardé dans le dossier maps/"; notifyViews(); }

    public Labyrinthe getLabyBase() { return labyBase; }
    public List<Labyrinthe> getLabys() { return labys; }
    public Class<? extends Cases> getSelectedCaseType() { return selectedCaseType; }
    public String getSelectedPropId() { return selectedPropId; }
    public int getPropRotation() { return propRotation; }
    public EditorTool getTool() { return tool; }
    public String getMessage() { return message; }
}
