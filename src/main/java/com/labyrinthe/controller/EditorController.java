package com.labyrinthe.controller;

import com.labyrinthe.app.MainApp;
import com.labyrinthe.model.editor.EditorModel;
import com.labyrinthe.model.editor.EditorTool;
import com.labyrinthe.model.world.Cases;
import com.labyrinthe.model.world.Direction;
import com.labyrinthe.view.editor.EditorView;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;

/** Souris (canvas, boutons, palette) et raccourcis clavier de l'éditeur -> EditorModel / EditorView. */
public class EditorController implements EventHandler<MouseEvent> {
    private final EditorModel model;
    private final MainApp app;
    private EditorView view;

    public EditorController(EditorModel model, MainApp app) { this.model = model; this.app = app; }

    public void setView(EditorView view) {
        this.view = view;
        view.getZoomSlider().valueProperty().addListener((o, a, b) -> view.setZoomSize(b.intValue()));
        view.getRoot().addEventFilter(ScrollEvent.SCROLL, e -> {   // Ctrl + molette = zoom
            if (e.isControlDown()) {
                view.getZoomSlider().setValue(view.getZoomSlider().getValue() + (e.getDeltaY() > 0 ? 3 : -3));
                e.consume();
            }
        });
    }

    public void attachKeyboard(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getTarget() instanceof javafx.scene.control.TextInputControl) return;
            if (e.isControlDown() && e.getCode() == KeyCode.Z) model.undo();
            else if (e.isControlDown() && e.getCode() == KeyCode.Y) model.redo();
            else if (e.isControlDown() && e.getCode() == KeyCode.S) model.saveMaps();
            else if (e.getCode() == KeyCode.R) model.rotateProp();
        });
    }

    @Override
    public void handle(MouseEvent e) {
        if (e.getSource() == view.getCanvas()) canvas(e);
        else if (e.getSource() instanceof Node n && e.getEventType() == MouseEvent.MOUSE_CLICKED) button(n.getUserData());
    }

    @SuppressWarnings("unchecked")
    private void button(Object data) {
        if (data instanceof Class<?> c) { model.selectCase((Class<? extends Cases>) c); return; }
        if (!(data instanceof String id)) return;
        if (id.startsWith("prop:")) { model.selectProp(id.substring(5)); return; }
        if (id.startsWith("ext-")) { model.extendMap(Direction.valueOf(id.substring(4))); return; }
        switch (id) {
            case "menu" -> app.showMainMenu();
            case "save" -> model.saveMaps();
            case "undo" -> model.undo();
            case "redo" -> model.redo();
            case "rotate" -> model.rotateProp();
            case "tool-erase" -> model.setTool(EditorTool.ERASE_PROP);
            case "tool-start" -> model.setTool(EditorTool.START);
            case "play" -> app.startGame(model.getLabyBase().clone());
            case "new" -> view.askMapSize().ifPresent(s -> model.newMap(s[0], s[1]));
            case "change" -> { int i = view.chooseMap(model.getLabys()); if (i >= 0) model.selectMap(i); }
            default -> { }
        }
    }

    private void canvas(MouseEvent e) {
        double z = view.getZoomSize(), fx = e.getX() / z, fy = e.getY() / z;
        double sx = Math.round(fx * 2) / 2.0, sy = Math.round(fy * 2) / 2.0;
        var type = e.getEventType();
        if (type == MouseEvent.MOUSE_EXITED) { view.clearHover(); return; }
        if (type == MouseEvent.MOUSE_MOVED) { view.setHover(fx, fy); return; }
        if (type == MouseEvent.MOUSE_RELEASED) { model.commit(); return; }
        boolean pressed = type == MouseEvent.MOUSE_PRESSED, dragged = type == MouseEvent.MOUSE_DRAGGED;
        if (!pressed && !dragged) return;
        view.setHover(fx, fy);
        if (e.getButton() == MouseButton.SECONDARY) { model.eraseProp(fx, fy); return; }
        switch (model.getTool()) {
            case TILE -> model.placeCase((int) Math.floor(fx), (int) Math.floor(fy));
            case PROP -> { if (pressed) model.placeProp(sx, sy); }
            case ERASE_PROP -> model.eraseProp(fx, fy);
            case START -> { if (pressed) model.setStart(sx, sy); }
        }
    }
}
