package com.labyrinthe.view.assets;

import com.labyrinthe.view.GraphicSettings;
import javafx.scene.shape.TriangleMesh;
import java.util.ArrayList;
import java.util.List;

/** Fusionne plein de quads dans un seul TriangleMesh (une seule texture). */
public class MeshBuilder {
    private final List<Float> pts = new ArrayList<>();
    private final List<Float> tex = new ArrayList<>();
    private final List<Integer> faces = new ArrayList<>();
    private int count;

    /** p = 4 points (x,y,z) ; uv = 4 coordonnées ; out = direction de la face visible. Le sens est corrigé automatiquement. */
    public void quad(double[][] p, double[][] uv, double[] out) {
        double[] a = p[0], b = p[1], c = p[2];
        double[] u = {b[0] - a[0], b[1] - a[1], b[2] - a[2]}, w = {c[0] - a[0], c[1] - a[1], c[2] - a[2]};
        double nx = u[1] * w[2] - u[2] * w[1], ny = u[2] * w[0] - u[0] * w[2], nz = u[0] * w[1] - u[1] * w[0];
        boolean ok = nx * out[0] + ny * out[1] + nz * out[2] > 0;
        if (GraphicSettings.FLIP_WINDING) ok = !ok;
        int[] order = ok ? new int[]{0, 1, 2, 3} : new int[]{3, 2, 1, 0};
        int base = count;
        for (int i : order) {
            for (double v : p[i]) pts.add((float) v);
            tex.add((float) uv[i][0]); tex.add((float) uv[i][1]);
            count++;
        }
        add(base, base + 1, base + 2); add(base, base + 2, base + 3);
    }
    private void add(int a, int b, int c) { faces.add(a); faces.add(a); faces.add(b); faces.add(b); faces.add(c); faces.add(c); }

    public boolean isEmpty() { return count == 0; }
    public TriangleMesh build() {
        TriangleMesh m = new TriangleMesh();
        float[] fp = new float[pts.size()]; for (int i = 0; i < fp.length; i++) fp[i] = pts.get(i);
        float[] ft = new float[tex.size()]; for (int i = 0; i < ft.length; i++) ft[i] = tex.get(i);
        int[] ff = new int[faces.size()]; for (int i = 0; i < ff.length; i++) ff[i] = faces.get(i);
        m.getPoints().setAll(fp); m.getTexCoords().setAll(ft); m.getFaces().setAll(ff);
        return m;
    }
}
