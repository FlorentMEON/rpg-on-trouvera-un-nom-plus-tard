package com.labyrinthe.view.menus;

import com.labyrinthe.model.ObservableModel;
import com.labyrinthe.model.game.Jeu;
import com.labyrinthe.view.Styles;
import com.labyrinthe.view.View;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class PauseMenuView implements View {
    private final StackPane root = new StackPane();

    public PauseMenuView(EventHandler<MouseEvent> h) {
        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER);
        Label t = new Label("PAUSE");
        t.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: #f4e2a8;");
        box.getChildren().addAll(t, Styles.button("Reprendre", "resume", h), Styles.button("Menu principal", "menu", h));
        root.getChildren().add(box);
        root.setStyle("-fx-background-color: rgba(0,0,0,0.6);");
        root.setVisible(false);
    }
    public StackPane getRoot() { return root; }
    @Override public void update(ObservableModel m) { if (m instanceof Jeu j) root.setVisible(j.isPaused()); }
}
