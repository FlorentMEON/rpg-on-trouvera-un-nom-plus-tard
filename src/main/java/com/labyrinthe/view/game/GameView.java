package com.labyrinthe.view.game;

import com.labyrinthe.model.ObservableModel;
import com.labyrinthe.model.game.Jeu;
import com.labyrinthe.model.objects.Entity;
import com.labyrinthe.model.objects.Player;
import com.labyrinthe.model.objects.Prop;
import com.labyrinthe.view.GraphicSettings;
import com.labyrinthe.view.View;
import com.labyrinthe.view.menus.PauseMenuView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import java.util.*;

public class GameView implements View {
    private static final double T = GraphicSettings.TAILLE;

    private final StackPane root = new StackPane();
    private final Group world = new Group(), entityLayer = new Group(), shadowLayer = new Group();
    private final WorldRenderer worldRenderer = new WorldRenderer();
    private final Map<Entity, SpriteView> entityRenderers = new LinkedHashMap<>();
    private final PauseMenuView pauseMenu;
    private final DialogueView dialogueView = new DialogueView();
    private final Label hearts = new Label(), hint = new Label("E : interagir");
    private final PerspectiveCamera camera = new PerspectiveCamera(true);
    private final Translate camPos = new Translate();
    private final PointLight sun = new PointLight(Color.rgb(255, 244, 224));
    private double camX, camZ;
    private boolean camInit;
    private long frame;

    public GameView(Jeu jeu, javafx.event.EventHandler<javafx.scene.input.MouseEvent> menuHandler) {
        // --- monde 3D
        world.getChildren().add(worldRenderer.render(jeu.getLaby()));
        Group props = new Group();
        for (Prop p : jeu.getProps()) props.getChildren().add(PropNode.create(p));
        for (Entity e : jeu.getAllEntities()) entityRenderers.put(e, new SpriteView(e));
        for (SpriteView sv : entityRenderers.values()) shadowLayer.getChildren().add(sv.getShadow());
        // ordre de dessin : sol, props (opaques), ombres, sprites (triés de l'arrière vers l'avant)
        world.getChildren().addAll(props, shadowLayer, entityLayer, new AmbientLight(Color.rgb(150, 150, 165)), sun);

        camera.setFieldOfView(30); camera.setNearClip(10); camera.setFarClip(30000);
        camera.getTransforms().addAll(camPos, new Rotate(-GraphicSettings.TILT, Rotate.X_AXIS));
        SubScene sub = new SubScene(world, 1280, 720, true, SceneAntialiasing.BALANCED);
        sub.setFill(Color.rgb(24, 34, 48));
        sub.setCamera(camera);
        sub.widthProperty().bind(root.widthProperty());
        sub.heightProperty().bind(root.heightProperty());

        // --- interface (HUD)
        hearts.setStyle("-fx-text-fill: #ff4a5a; -fx-font-size: 30px; -fx-effect: dropshadow(gaussian, black, 4, 0.8, 1, 1);");
        StackPane.setAlignment(hearts, Pos.TOP_LEFT); StackPane.setMargin(hearts, new Insets(10, 16, 0, 16));
        hint.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-background-color: rgba(0,0,0,0.55); -fx-padding: 6 14 6 14; -fx-background-radius: 10;");
        StackPane.setAlignment(hint, Pos.BOTTOM_CENTER); StackPane.setMargin(hint, new Insets(0, 0, 40, 0));
        hint.setVisible(false);
        StackPane.setAlignment(dialogueView, Pos.BOTTOM_CENTER); StackPane.setMargin(dialogueView, new Insets(0, 20, 28, 20));
        pauseMenu = new PauseMenuView(menuHandler);
        root.getChildren().addAll(sub, hearts, hint, dialogueView, pauseMenu.getRoot());
        root.setPrefSize(1280, 720);
        jeu.addView(this);
        update(jeu);
    }

    public StackPane getRoot() { return root; }

    @Override
    public void update(ObservableModel m) {
        if (!(m instanceof Jeu jeu)) return;
        frame++;
        for (SpriteView sv : entityRenderers.values()) sv.update(frame);
        // tri de l'arrière vers l'avant (y croissant à l'écran = plus proche de la caméra)
        List<SpriteView> sorted = new ArrayList<>(entityRenderers.values());
        sorted.sort(Comparator.comparingDouble(s -> s.getEntity().getY()));
        List<Node> nodes = new ArrayList<>();
        for (SpriteView s : sorted) nodes.add(s.getSprite());
        if (!nodes.equals(entityLayer.getChildren())) entityLayer.getChildren().setAll(nodes);

        Player p = jeu.getPlayer();
        entityRenderers.get(p).getSprite().setOpacity(p.isInvulnerable() && (frame / 4) % 2 == 0 ? 0.4 : 1.0);

        // caméra qui suit le joueur
        double tx = p.getX() * T, tz = -p.getY() * T;
        if (!camInit) { camX = tx; camZ = tz; camInit = true; }
        camX += (tx - camX) * 0.12; camZ += (tz - camZ) * 0.12;
        double d = GraphicSettings.viewDistance() * T, tilt = Math.toRadians(GraphicSettings.TILT);
        camPos.setX(camX); camPos.setY(-d * Math.sin(tilt)); camPos.setZ(camZ - d * Math.cos(tilt));
        sun.setTranslateX(camX - 3 * T); sun.setTranslateY(-14 * T); sun.setTranslateZ(camZ - 6 * T);

        // HUD
        hearts.setText("♥".repeat(Math.max(0, p.getPv())) + "♡".repeat(Math.max(0, p.getPvMax() - p.getPv())));
        dialogueView.show(jeu.getDialogue());
        hint.setVisible(jeu.getDialogue() == null && !jeu.isPaused() && jeu.findInteractable(p) != null);
        pauseMenu.update(jeu);
    }
}
