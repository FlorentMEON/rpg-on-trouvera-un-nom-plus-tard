package com.labyrinthe.view;

import com.labyrinthe.model.ObservableModel;

/** Observateur : une vue se redessine quand le modèle observé le lui demande. */
public interface View {
    void update(ObservableModel m);
}
