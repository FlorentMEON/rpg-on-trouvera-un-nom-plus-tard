package com.labyrinthe.view;

import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;

public final class Styles {
    private Styles() {}
    public static final String BG = "-fx-background-color: linear-gradient(to bottom, #1d2a44, #3b5878);";
    private static final String BTN = "-fx-background-color: linear-gradient(#f4e2a8, #c9a24d); -fx-text-fill: #3a2a10; -fx-font-size: 18px;"
            + "-fx-font-weight: bold; -fx-background-radius: 8; -fx-border-color: #6b4a1a; -fx-border-radius: 8; -fx-border-width: 2; -fx-cursor: hand;";
    private static final String BTN_HOVER = BTN.replace("#f4e2a8", "#fff3c4");

    public static Button button(String text, String id, EventHandler<MouseEvent> handler) {
        Button b = new Button(text);
        b.setUserData(id);
        b.setPrefWidth(280); b.setPrefHeight(44);
        b.setStyle(BTN);
        b.setOnMouseEntered(e -> b.setStyle(BTN_HOVER));
        b.setOnMouseExited(e -> b.setStyle(BTN));
        b.setOnMouseClicked(handler);
        return b;
    }
    public static Label title(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 52px; -fx-font-weight: bold; -fx-text-fill: #f4e2a8; -fx-effect: dropshadow(gaussian, black, 8, 0.6, 2, 2);");
        return l;
    }
}
