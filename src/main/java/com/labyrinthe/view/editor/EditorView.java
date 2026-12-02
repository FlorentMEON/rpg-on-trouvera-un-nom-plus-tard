package com.labyrinthe.view.editor;

import com.labyrinthe.model.ObservableModel;
import com.labyrinthe.model.editor.EditorModel;
import com.labyrinthe.model.editor.EditorTool;
import com.labyrinthe.model.objects.PropDefinition;
import com.labyrinthe.model.persistence.PropCatalog;
import com.labyrinthe.model.world.*;
import com.labyrinthe.view.View;
import com.labyrinthe.view.assets.AssetCache;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Vue 2D (de dessus) de l'éditeur de carte. */
public class EditorView implements View {
    private final EditorModel model;
    private final BorderPane root = new BorderPane();
    private final Canvas canvas = new Canvas();
    private final Slider zoomSlider = new Slider(8, 60, 28);
    private final Label status = new Label();
    private final ListCasesEditorView paletteView;
    private int zoomSize = 28;
    private double hoverX, hoverY;
    private boolean hover;

    public EditorView(EditorModel model, EventHandler<MouseEvent> handler) {
        this.model = model;
        root.setStyle("-fx-background-color: rgb(80, 89, 107);");

        HBox bar = new HBox(8);
        bar.setPadding(new Insets(6)); bar.setAlignment(Pos.CENTER_LEFT);
        bar.getChildren().addAll(btn("⌂ Menu", "menu", handler), btn("Changer de carte", "change", handler), btn("Nouvelle carte", "new", handler),
                btn("Sauvegarder", "save", handler), btn("↩", "undo", handler), btn("↪", "redo", handler), new Separator(javafx.geometry.Orientation.VERTICAL),
                btn("Étendre ↑", "ext-UP", handler), btn("↓", "ext-DOWN", handler), btn("←", "ext-LEFT", handler), btn("→", "ext-RIGHT", handler),
                new Separator(javafx.geometry.Orientation.VERTICAL),
                btn("Rotation prop (R)", "rotate", handler), btn("Gomme prop", "tool-erase", handler), btn("Point de départ", "tool-start", handler),
                new Separator(javafx.geometry.Orientation.VERTICAL), btn("▶ Tester", "play", handler));
        ScrollPane barScroll = new ScrollPane(bar);
        barScroll.setFitToHeight(true); barScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        barScroll.setStyle("-fx-background: rgb(60,68,84); -fx-background-color: rgb(60,68,84);");
        root.setTop(barScroll);

        paletteView = new ListCasesEditorView(handler);
        root.setLeft(paletteView.getRoot());

        canvas.setOnMousePressed(handler); canvas.setOnMouseDragged(handler); canvas.setOnMouseReleased(handler);
        canvas.setOnMouseMoved(handler); canvas.setOnMouseExited(handler);
        ScrollPane scroll = new ScrollPane(canvas);
        scroll.setStyle("-fx-background: rgb(40,46,58); -fx-background-color: rgb(40,46,58);");
        root.setCenter(scroll);

        zoomSlider.setMaxWidth(200);
        status.setStyle("-fx-text-fill: white;");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label z = new Label("Zoom"); z.setStyle("-fx-text-fill: white;");
        HBox bottom = new HBox(10, status, spacer, z, zoomSlider);
        bottom.setPadding(new Insets(5, 10, 5, 10)); bottom.setAlignment(Pos.CENTER_LEFT);
        root.setBottom(bottom);

        model.addView(this); model.addView(paletteView);
        update(model);
    }

    private Button btn(String text, String id, EventHandler<MouseEvent> h) {
        Button b = new Button(text); b.setUserData(id); b.setOnMouseClicked(h); b.setFocusTraversable(false); return b;
    }

    public BorderPane getRoot() { return root; }
    public Canvas getCanvas() { return canvas; }
    public Slider getZoomSlider() { return zoomSlider; }
    public int getZoomSize() { return zoomSize; }
    public void setZoomSize(int z) { zoomSize = Math.max(6, Math.min(60, z)); redraw(); }
    public void setHover(double fx, double fy) { hover = true; hoverX = fx; hoverY = fy; redraw(); }
    public void clearHover() { hover = false; redraw(); }

    @Override public void update(ObservableModel m) { redraw(); }

    // ---------- dialogues
    public Optional<int[]> askMapSize() {
        TextInputDialog d = new TextInputDialog("40x30");
        d.setTitle("Nouvelle carte"); d.setHeaderText("Taille de la carte (largeur x hauteur)");
        return d.showAndWait().map(s -> {
            try { String[] p = s.toLowerCase().trim().split("x"); return new int[]{Math.max(5, Integer.parseInt(p[0].trim())), Math.max(5, Integer.parseInt(p[1].trim()))}; }
            catch (Exception e) { return null; }
        });
    }
    /** @return l'index de la carte choisie, ou -1. */
    public int chooseMap(List<Labyrinthe> labys) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < labys.size(); i++) names.add(i + " - " + labys.get(i).getName());
        ChoiceDialog<String> d = new ChoiceDialog<>(names.get(Math.max(0, labys.indexOf(model.getLabyBase()))), names);
        d.setTitle("Changer de carte"); d.setHeaderText("Choisir la carte à éditer");
        return d.showAndWait().map(names::indexOf).orElse(-1);
    }

    // ---------- dessin
    private void redraw() {
        Labyrinthe l = model.getLabyBase();
        int z = zoomSize;
        canvas.setWidth(l.getWidth() * z); canvas.setHeight(l.getHeight() * z);
        GraphicsContext g = canvas.getGraphicsContext2D();
        for (int x = 0; x < l.getWidth(); x++) for (int y = 0; y < l.getHeight(); y++) {
            Cases c = l.getCase(x, y);
            Image img = AssetCache.tile(c.getId());
            if (img != null) g.drawImage(img, x * z, y * z, z, z);
            else { g.setFill((x + y) % 2 == 0 ? Color.rgb(25, 25, 35) : Color.rgb(35, 35, 48)); g.fillRect(x * z, y * z, z, z); }
        }
        if (z >= 14) {
            g.setStroke(Color.rgb(0, 0, 0, 0.18)); g.setLineWidth(1);
            for (int x = 0; x <= l.getWidth(); x++) g.strokeLine(x * z + .5, 0, x * z + .5, l.getHeight() * z);
            for (int y = 0; y <= l.getHeight(); y++) g.strokeLine(0, y * z + .5, l.getWidth() * z, y * z + .5);
        }
        for (PropPlacement p : l.getProps()) drawProp(g, p.propId(), p.x(), p.y(), p.rotation(), 1.0);
        for (SpawnPlacement s : l.getSpawns()) {
            g.setFill(s.kind().equals("npc") ? Color.rgb(70, 130, 255) : Color.rgb(230, 70, 70));
            g.fillOval((s.x() - 0.35) * z, (s.y() - 0.35) * z, 0.7 * z, 0.7 * z);
            g.setFill(Color.WHITE); g.setTextAlign(TextAlignment.CENTER);
            g.fillText(s.kind().equals("npc") ? "N" : "E", s.x() * z, s.y() * z + 4);
        }
        drawStart(g, l.getStartX(), l.getStartY(), 1.0);
        if (hover) drawHover(g, l);
        status.setText("Carte « " + l.getName() + " » " + l.getWidth() + "x" + l.getHeight() + "   |   Outil : " + model.getTool()
                + (model.getTool() == EditorTool.PROP ? "  (rotation " + model.getPropRotation() + "°)" : "")
                + "   |   Clic droit : effacer un prop   |   Ctrl+Z / Ctrl+S   " + model.getMessage());
    }

    private void drawProp(GraphicsContext g, String id, double px, double py, int rot, double alpha) {
        PropDefinition d = PropCatalog.get(id);
        if (d == null) return;
        boolean sw = Math.floorMod(rot, 180) == 90;
        double w = sw ? d.getHitboxDepth() : d.getHitboxWidth(), h = sw ? d.getHitboxWidth() : d.getHitboxDepth(), z = zoomSize;
        double x0 = (px - w / 2) * z, y0 = (py - h / 2) * z;
        g.setGlobalAlpha(alpha);
        Image icon = d.getIcon() != null ? AssetCache.image("/props/" + id + "/" + d.getIcon()) : null;
        if (icon != null) g.drawImage(icon, x0, y0, w * z, h * z);
        else { g.setFill(Color.web(d.getColor())); g.fillRect(x0, y0, w * z, h * z); }
        g.setStroke(Color.rgb(20, 20, 20, 0.9)); g.setLineWidth(1.5); g.strokeRect(x0, y0, w * z, h * z);
        // trait épais = face avant (celle qui regarde le joueur à rotation 0 : le sud)
        double[] f = switch (Math.floorMod(rot, 360)) { case 90 -> new double[]{-1, 0}; case 180 -> new double[]{0, -1}; case 270 -> new double[]{1, 0}; default -> new double[]{0, 1}; };
        g.setStroke(Color.GOLD); g.setLineWidth(3);
        double cx = px * z, cy = py * z;
        if (f[0] == 0) g.strokeLine(cx - w * z / 2 + 2, cy + f[1] * h * z / 2, cx + w * z / 2 - 2, cy + f[1] * h * z / 2);
        else g.strokeLine(cx + f[0] * w * z / 2, cy - h * z / 2 + 2, cx + f[0] * w * z / 2, cy + h * z / 2 - 2);
        g.setGlobalAlpha(1);
    }
    private void drawStart(GraphicsContext g, double x, double y, double alpha) {
        double z = zoomSize;
        g.setGlobalAlpha(alpha);
        g.setFill(Color.GOLD); g.fillOval((x - 0.4) * z, (y - 0.4) * z, 0.8 * z, 0.8 * z);
        g.setFill(Color.BLACK); g.setTextAlign(TextAlignment.CENTER); g.fillText("P", x * z, y * z + 4);
        g.setGlobalAlpha(1);
    }
    private void drawHover(GraphicsContext g, Labyrinthe l) {
        double z = zoomSize;
        switch (model.getTool()) {
            case TILE -> { g.setStroke(Color.GOLD); g.setLineWidth(2); g.strokeRect(Math.floor(hoverX) * z, Math.floor(hoverY) * z, z, z); }
            case PROP -> { if (model.getSelectedPropId() != null) drawProp(g, model.getSelectedPropId(), Math.round(hoverX * 2) / 2.0, Math.round(hoverY * 2) / 2.0, model.getPropRotation(), 0.6); }
            case START -> drawStart(g, Math.round(hoverX * 2) / 2.0, Math.round(hoverY * 2) / 2.0, 0.6);
            case ERASE_PROP -> { g.setStroke(Color.RED); g.setLineWidth(2); g.strokeOval((hoverX - 0.6) * z, (hoverY - 0.6) * z, 1.2 * z, 1.2 * z); }
        }
    }
}
