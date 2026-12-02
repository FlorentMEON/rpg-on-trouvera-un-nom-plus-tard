package com.labyrinthe.view.game;

import com.labyrinthe.model.game.Dialogue;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DialogueView extends VBox {
    private final Label speaker = new Label(), text = new Label(), next = new Label("▼  [E]");

    public DialogueView() {
        super(8);
        setMaxWidth(900); setMaxHeight(USE_PREF_SIZE); setPadding(new Insets(14, 22, 14, 22));
        setStyle("-fx-background-color: rgba(14,20,52,0.9); -fx-border-color: #e8d9a0; -fx-border-width: 3; -fx-border-radius: 12; -fx-background-radius: 12;");
        speaker.setStyle("-fx-text-fill: #ffd86b; -fx-font-size: 20px; -fx-font-weight: bold;");
        text.setStyle("-fx-text-fill: white; -fx-font-size: 20px;");
        text.setWrapText(true); text.setMinHeight(66); text.setPrefHeight(66);
        next.setStyle("-fx-text-fill: #ffd86b; -fx-font-size: 14px;");
        next.setMaxWidth(Double.MAX_VALUE); next.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        getChildren().addAll(speaker, text, next);
        setVisible(false);
    }
    public void show(Dialogue d) {
        setVisible(d != null);
        if (d == null) return;
        speaker.setText(d.getSpeaker());
        text.setText(d.getVisibleText());
        next.setVisible(d.isLineComplete());
    }
}
