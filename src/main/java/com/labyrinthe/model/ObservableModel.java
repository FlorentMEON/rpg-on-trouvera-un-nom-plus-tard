package com.labyrinthe.model;

import com.labyrinthe.view.View;
import java.util.ArrayList;
import java.util.List;

/** Base de tous les modèles : implémente le patron Observateur (Modèle -> Vues). */
public abstract class ObservableModel {
    private final List<View> views = new ArrayList<>();

    public void addView(View v) { if (!views.contains(v)) views.add(v); }
    public void removeView(View v) { views.remove(v); }
    public void notifyViews() {
        for (View v : new ArrayList<>(views)) v.update(this);
    }
}
