package com.labyrinthe.view.menus;

import com.labyrinthe.model.ObservableModel;
import com.labyrinthe.view.Styles;
import com.labyrinthe.view.View;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

public class MainMenuView implements View {
    private final VBox root = new VBox(16);

    public MainMenuView(EventHandler<MouseEvent> h) {
        root.setAlignment(Pos.CENTER); root.setStyle(Styles.BG);
        Label sub = new Label("Un RPG en 2D-3D");
        sub.setStyle("-fx-text-fill: #cfd8ea; -fx-font-size: 18px;");
        root.getChildren().addAll(Styles.title("LABYRINTHE"), sub, new Label(),
                Styles.button("Jouer", "play", h), Styles.button("Éditeur de carte", "editor", h),
                Styles.button("Paramètres", "settings", h), Styles.button("Quitter", "quit", h));
    }
    public VBox getRoot() { return root; }
    @Override public void update(ObservableModel m) { /* menu statique */ }
}
