package com.labyrinthe.controller;

import com.labyrinthe.app.MainApp;
import com.labyrinthe.view.GraphicSettings;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;

/** Gère les boutons des menus (l'identifiant du bouton est dans son userData). */
public class MenuController implements EventHandler<MouseEvent> {
    private final MainApp app;
    public MenuController(MainApp app) { this.app = app; }

    @Override
    public void handle(MouseEvent event) {
        if (!(event.getSource() instanceof Node n) || !(n.getUserData() instanceof String id)) return;
        switch (id) {
            case "play" -> app.startGame(null);
            case "editor" -> app.openEditor();
            case "settings" -> app.showSettings();
            case "quit" -> app.quit();
            case "back" -> app.showMainMenu();
            case "resume" -> app.resumeGame();
            case "menu" -> app.showMainMenu();
            case "res" -> { GraphicSettings.SETTINGS.nextResolution(); app.applyResolution(); }
            case "dist" -> GraphicSettings.SETTINGS.nextDistance();
            default -> { }
        }
    }
}
