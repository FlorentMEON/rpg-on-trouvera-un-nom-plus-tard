package com.labyrinthe.app;

import com.labyrinthe.controller.EditorController;
import com.labyrinthe.controller.InputController;
import com.labyrinthe.controller.MenuController;
import com.labyrinthe.model.editor.EditorModel;
import com.labyrinthe.model.game.Commande;
import com.labyrinthe.model.game.Jeu;
import com.labyrinthe.model.persistence.LabyLoader;
import com.labyrinthe.model.world.Labyrinthe;
import com.labyrinthe.view.GraphicSettings;
import com.labyrinthe.view.editor.EditorView;
import com.labyrinthe.view.game.GameView;
import com.labyrinthe.view.menus.MainMenuView;
import com.labyrinthe.view.menus.SettingsView;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage primaryStage;
    private MenuController menuController;
    private GameLoop gameLoop;
    private Jeu jeu;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        menuController = new MenuController(this);
        stage.setTitle("Labyrinthe");
        showMainMenu();
        stage.show();
    }

    private void show(Parent root, String title) {
        stopLoop();
        int[] r = GraphicSettings.resolution();
        Scene scene = new Scene(root, r[0], r[1]);
        primaryStage.setScene(scene);
        primaryStage.setTitle(title);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }
    private void stopLoop() { if (gameLoop != null) { gameLoop.stop(); gameLoop = null; } }

    public void showMainMenu() { show(new MainMenuView(menuController).getRoot(), "Labyrinthe"); }
    public void showSettings() { show(new SettingsView(GraphicSettings.SETTINGS, menuController).getRoot(), "Paramètres"); }
    public void applyResolution() { showSettings(); }

    /** @param laby carte à jouer (null = première carte disponible) */
    public void startGame(Labyrinthe laby) {
        if (laby == null) laby = LabyLoader.loadLabys().get(0);
        jeu = new Jeu(laby.clone());
        Commande commande = new Commande();
        GameView view = new GameView(jeu, menuController);
        show(view.getRoot(), "Labyrinthe - " + laby.getName());
        primaryStage.getScene().addEventHandler(KeyEvent.ANY, new InputController(commande, jeu));
        gameLoop = new GameLoop(jeu, commande);
        gameLoop.start();
    }
    public void resumeGame() { if (jeu != null && jeu.isPaused()) jeu.togglePause(); }

    public void openEditor() {
        EditorModel model = new EditorModel(LabyLoader.loadLabys());
        EditorController controller = new EditorController(model, this);
        EditorView view = new EditorView(model, controller);
        controller.setView(view);
        show(view.getRoot(), "Éditeur de carte");
        controller.attachKeyboard(primaryStage.getScene());
    }
    public void quit() { stopLoop(); primaryStage.close(); }

    public static void main(String[] args) { launch(args); }
}
