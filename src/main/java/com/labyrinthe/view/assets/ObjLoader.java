package com.labyrinthe.view.assets;

import com.labyrinthe.view.GraphicSettings;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Chargeur minimal de modèles Wavefront .obj (+ .mtl : Kd et map_Kd).
 * Convention d'export (Blender) : Y vers le haut, l'avant du modèle vers +Z.
 * 1 unité du modèle = 1 case.
 */
public final class ObjLoader {
    private record Part(TriangleMesh mesh, PhongMaterial material) {}
    private static final Map<String, List<Part>> CACHE = new HashMap<>();
    private ObjLoader() {}

    /** Crée un nouveau noeud (les maillages sont partagés entre instances). */
    public static Group instantiate(String dir, String file, double scale) {
        List<Part> parts = CACHE.computeIfAbsent(dir + file + "@" + scale, k -> load(dir, file, scale));
        Group g = new Group();
        for (Part p : parts) {
            MeshView mv = new MeshView(p.mesh());
            mv.setMaterial(p.material()); mv.setCullFace(javafx.scene.shape.CullFace.NONE);
            g.getChildren().add(mv);
        }
        return g;
    }

    private static BufferedReader open(String path) {
        InputStream in = ObjLoader.class.getResourceAsStream(path);
        return in == null ? null : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    private static List<Part> load(String dir, String file, double scale) {
        List<Part> res = new ArrayList<>();
        List<float[]> v = new ArrayList<>(), vt = new ArrayList<>();
        Map<String, List<int[][]>> faces = new LinkedHashMap<>();
        Map<String, PhongMaterial> mats = new HashMap<>();
        String current = "default";
        try (BufferedReader r = open(dir + file)) {
            if (r == null) throw new IllegalStateException("Modèle introuvable : " + dir + file);
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] t = line.split("\\s+");
                switch (t[0]) {
                    case "mtllib" -> mats.putAll(loadMtl(dir, t[1]));
                    case "usemtl" -> current = t[1];
                    case "v" -> v.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
                    case "vt" -> vt.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2])});
                    case "f" -> {
                        int[][] poly = new int[t.length - 1][2];
                        for (int i = 1; i < t.length; i++) {
                            String[] s = t[i].split("/", -1);
                            poly[i - 1][0] = idx(s[0], v.size());
                            poly[i - 1][1] = s.length > 1 && !s[1].isEmpty() ? idx(s[1], vt.size()) : 0;
                        }
                        faces.computeIfAbsent(current, k -> new ArrayList<>()).add(poly);
                    }
                    default -> { }
                }
            }
        } catch (Exception e) { throw new RuntimeException(e); }
        if (vt.isEmpty()) vt.add(new float[]{0, 0});

        // Y vers le haut -> Y vers le bas (JavaFX), l'avant (+Z) se tourne vers la caméra (-Z) : rotation de 180° autour de X.
        float[] pts = new float[v.size() * 3];
        for (int i = 0; i < v.size(); i++) {
            pts[i * 3] = (float) (v.get(i)[0] * scale * GraphicSettings.TAILLE);
            pts[i * 3 + 1] = (float) (-v.get(i)[1] * scale * GraphicSettings.TAILLE);
            pts[i * 3 + 2] = (float) (-v.get(i)[2] * scale * GraphicSettings.TAILLE);
        }
        float[] tex = new float[vt.size() * 2];
        for (int i = 0; i < vt.size(); i++) { tex[i * 2] = vt.get(i)[0]; tex[i * 2 + 1] = 1 - vt.get(i)[1]; }

        for (var e : faces.entrySet()) {
            List<Integer> f = new ArrayList<>();
            for (int[][] poly : e.getValue())
                for (int i = 1; i + 1 < poly.length; i++) {
                    int[][] tri = {poly[0], poly[i], poly[i + 1]};
                    if (GraphicSettings.FLIP_WINDING) tri = new int[][]{poly[0], poly[i + 1], poly[i]};
                    for (int[] p : tri) { f.add(p[0]); f.add(p[1]); }
                }
            TriangleMesh m = new TriangleMesh();
            m.getPoints().setAll(pts); m.getTexCoords().setAll(tex);
            int[] fa = new int[f.size()]; for (int i = 0; i < fa.length; i++) fa[i] = f.get(i);
            m.getFaces().setAll(fa);
            PhongMaterial mat = mats.get(e.getKey());
            if (mat == null) { mat = new PhongMaterial(Color.LIGHTGRAY); }
            res.add(new Part(m, mat));
        }
        return res;
    }

    private static int idx(String s, int size) {
        int i = Integer.parseInt(s);
        return i > 0 ? i - 1 : size + i;
    }

    private static Map<String, PhongMaterial> loadMtl(String dir, String file) {
        Map<String, PhongMaterial> res = new HashMap<>();
        try (BufferedReader r = open(dir + file)) {
            if (r == null) return res;
            PhongMaterial cur = null; String line;
            while ((line = r.readLine()) != null) {
                String[] t = line.trim().split("\\s+");
                if (t.length < 2) continue;
                switch (t[0]) {
                    case "newmtl" -> { cur = new PhongMaterial(Color.LIGHTGRAY); res.put(t[1], cur); }
                    case "Kd" -> { if (cur != null && t.length >= 4) cur.setDiffuseColor(Color.color(clamp(t[1]), clamp(t[2]), clamp(t[3]))); }
                    case "map_Kd" -> {
                        Image img = AssetCache.image(dir + t[t.length - 1]);
                        if (cur != null && img != null) { cur.setDiffuseColor(Color.WHITE); cur.setDiffuseMap(img); }
                    }
                    default -> { }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return res;
    }
    private static double clamp(String s) { return Math.max(0, Math.min(1, Double.parseDouble(s))); }
}
