package com.labyrinthe.view.menus;

import com.labyrinthe.model.ObservableModel;
import com.labyrinthe.model.settings.SettingsModel;
import com.labyrinthe.view.GraphicSettings;
import com.labyrinthe.view.Styles;
import com.labyrinthe.view.View;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

public class SettingsView implements View {
    private final VBox root = new VBox(16);
    private final Button res, dist;

    public SettingsView(SettingsModel model, EventHandler<MouseEvent> h) {
        root.setAlignment(Pos.CENTER); root.setStyle(Styles.BG);
        res = Styles.button("", "res", h); dist = Styles.button("", "dist", h);
        res.setPrefWidth(380); dist.setPrefWidth(380);
        root.getChildren().addAll(Styles.title("Paramètres"), res, dist, Styles.button("Retour", "back", h));
        model.addView(this);
        update(model);
    }
    public VBox getRoot() { return root; }

    @Override
    public void update(ObservableModel m) {
        if (!(m instanceof SettingsModel s)) return;
        int[] r = GraphicSettings.RESOLUTION[s.getResolutionIndex()];
        res.setText("Résolution : " + r[0] + " x " + r[1]);
        dist.setText("Distance de vue : " + (int) GraphicSettings.DISTANCE_VUE[s.getDistanceIndex()]);
    }
}
