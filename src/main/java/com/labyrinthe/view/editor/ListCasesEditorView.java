package com.labyrinthe.view.editor;

import com.labyrinthe.model.ObservableModel;
import com.labyrinthe.model.editor.EditorModel;
import com.labyrinthe.model.editor.EditorTool;
import com.labyrinthe.model.objects.PropDefinition;
import com.labyrinthe.model.persistence.PropCatalog;
import com.labyrinthe.model.world.CaseRegistry;
import com.labyrinthe.model.world.Cases;
import com.labyrinthe.view.View;
import com.labyrinthe.view.assets.AssetCache;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.LinkedHashMap;
import java.util.Map;

/** Palette de cases et de props de l'éditeur. */
public class ListCasesEditorView implements View {
    private static final String NORMAL = "-fx-border-color: transparent; -fx-border-width: 3; -fx-background-color: rgba(255,255,255,0.08);";
    private static final String SELECTED = "-fx-border-color: gold; -fx-border-width: 3; -fx-background-color: rgba(255,215,0,0.2);";
    private final ScrollPane root;
    private final Map<Object, VBox> cards = new LinkedHashMap<>();

    public ListCasesEditorView(EventHandler<MouseEvent> handler) {
        VBox content = new VBox(8);
        content.setPadding(new Insets(8));
        content.getChildren().add(header("Cases"));
        TilePane tiles = new TilePane(6, 6);
        for (Cases c : CaseRegistry.all()) {
            Image img = AssetCache.tile(c.getId());
            Node icon = img != null ? imageView(img) : new Rectangle(48, 48, Color.rgb(20, 20, 30));
            tiles.getChildren().add(card(c.getClass(), icon, c.getDisplayName(), handler));
        }
        content.getChildren().add(tiles);
        content.getChildren().add(header("Props"));
        TilePane props = new TilePane(6, 6);
        for (PropDefinition d : PropCatalog.all().values()) {
            Image img = d.getIcon() != null ? AssetCache.image("/props/" + d.getId() + "/" + d.getIcon()) : null;
            Node icon = img != null ? imageView(img) : new Rectangle(48, 48, Color.web(d.getColor()));
            props.getChildren().add(card("prop:" + d.getId(), icon, d.getDisplayName(), handler));
        }
        content.getChildren().add(props);
        root = new ScrollPane(content);
        root.setFitToWidth(true); root.setPrefWidth(226);
        root.setStyle("-fx-background: rgb(60,68,84); -fx-background-color: rgb(60,68,84);");
    }

    private Label header(String t) {
        Label l = new Label(t); l.setStyle("-fx-text-fill: #f4e2a8; -fx-font-weight: bold; -fx-font-size: 15px;"); return l;
    }
    private ImageView imageView(Image img) {
        ImageView iv = new ImageView(img); iv.setFitWidth(48); iv.setFitHeight(48); iv.setSmooth(false); return iv;
    }
    private VBox card(Object key, Node icon, String name, EventHandler<MouseEvent> handler) {
        Label l = new Label(name);
        l.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");
        VBox v = new VBox(2, new StackPane(icon), l);
        v.setAlignment(Pos.CENTER); v.setPrefWidth(96); v.setPadding(new Insets(4));
        v.setStyle(NORMAL); v.setUserData(key); v.setOnMouseClicked(handler);
        cards.put(key, v);
        return v;
    }
    public ScrollPane getRoot() { return root; }

    @Override
    public void update(ObservableModel m) {
        if (!(m instanceof EditorModel em)) return;
        Object sel = em.getTool() == EditorTool.TILE ? em.getSelectedCaseType()
                   : em.getTool() == EditorTool.PROP ? "prop:" + em.getSelectedPropId() : null;
        cards.forEach((k, v) -> v.setStyle(k.equals(sel) ? SELECTED : NORMAL));
    }
}
