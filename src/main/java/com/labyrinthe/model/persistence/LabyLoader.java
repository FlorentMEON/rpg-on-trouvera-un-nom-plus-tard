package com.labyrinthe.model.persistence;

import com.labyrinthe.model.world.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** Lecture / écriture des cartes (.laby). Dossier utilisateur : ./maps, sinon cartes par défaut des ressources. */
public final class LabyLoader {
    public static final Path MAPS_DIR = Paths.get("maps");
    private LabyLoader() {}

    public static List<Labyrinthe> loadLabys() {
        List<Labyrinthe> res = new ArrayList<>();
        try {
            if (Files.isDirectory(MAPS_DIR)) {
                try (Stream<Path> s = Files.list(MAPS_DIR)) {
                    for (Path p : (Iterable<Path>) s.filter(f -> f.toString().endsWith(".laby")).sorted()::iterator)
                        try (BufferedReader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) { res.add(parse(r)); }
                }
            }
            if (res.isEmpty()) {
                for (String n : ResourceScanner.list("/maps")) {
                    if (!n.endsWith(".laby")) continue;
                    try (BufferedReader r = new BufferedReader(new InputStreamReader(LabyLoader.class.getResourceAsStream("/maps/" + n), StandardCharsets.UTF_8))) { res.add(parse(r)); }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        if (res.isEmpty()) res.add(new Labyrinthe("Nouvelle carte", 30, 20));
        return res;
    }

    private static Labyrinthe parse(BufferedReader r) throws IOException {
        String name = "Carte"; int w = 20, h = 20; double sx = -1, sy = -1;
        List<String> rows = new ArrayList<>(), props = new ArrayList<>(), spawns = new ArrayList<>();
        boolean inTiles = false; String line;
        while ((line = r.readLine()) != null) {
            if (inTiles) { if (line.equals("end")) inTiles = false; else rows.add(line); continue; }
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] t = line.split(" ", 2);
            switch (t[0]) {
                case "name" -> name = t[1];
                case "size" -> { String[] s = t[1].split(" "); w = Integer.parseInt(s[0]); h = Integer.parseInt(s[1]); }
                case "start" -> { String[] s = t[1].split(" "); sx = Double.parseDouble(s[0]); sy = Double.parseDouble(s[1]); }
                case "tiles" -> inTiles = true;
                case "prop" -> props.add(t[1]);
                case "npc", "enemy" -> spawns.add(line);
            }
        }
        Labyrinthe l = new Labyrinthe(name, w, h);
        for (int y = 0; y < Math.min(h, rows.size()); y++)
            for (int x = 0; x < Math.min(w, rows.get(y).length()); x++) l.setCase(x, y, CaseRegistry.fromCode(rows.get(y).charAt(x)));
        if (sx >= 0) l.setStart(sx, sy);
        for (String p : props) {
            String[] s = p.split(" ");
            l.addProp(new PropPlacement(s[0], Double.parseDouble(s[1]), Double.parseDouble(s[2]), s.length > 3 ? Integer.parseInt(s[3]) : 0));
        }
        for (String sp : spawns) {
            String[] a = sp.split(" ", 5);   // kind sprite x y [name|l1|l2...]
            if (a[0].equals("npc")) {
                String[] parts = a[4].split("\\|");
                l.getSpawns().add(new SpawnPlacement("npc", a[1], Double.parseDouble(a[2]), Double.parseDouble(a[3]), parts[0],
                        new ArrayList<>(Arrays.asList(parts).subList(1, parts.length))));
            } else l.getSpawns().add(new SpawnPlacement("enemy", a[1], Double.parseDouble(a[2]), Double.parseDouble(a[3]), "", List.of()));
        }
        return l;
    }

    public static void saveLabys(List<Labyrinthe> labs) {
        try {
            Files.createDirectories(MAPS_DIR);
            int i = 0;
            for (Labyrinthe l : labs) {
                String file = l.getName().toLowerCase().replaceAll("[^a-z0-9]+", "_") + ".laby";
                try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(MAPS_DIR.resolve(file), StandardCharsets.UTF_8))) {
                    w.println("name " + l.getName());
                    w.println("size " + l.getWidth() + " " + l.getHeight());
                    w.println(String.format(Locale.ROOT, "start %.1f %.1f", l.getStartX(), l.getStartY()));
                    w.println("tiles");
                    for (int y = 0; y < l.getHeight(); y++) {
                        StringBuilder sb = new StringBuilder();
                        for (int x = 0; x < l.getWidth(); x++) sb.append(l.getCase(x, y).getCode());
                        w.println(sb);
                    }
                    w.println("end");
                    for (PropPlacement p : l.getProps()) w.println(String.format(Locale.ROOT, "prop %s %.1f %.1f %d", p.propId(), p.x(), p.y(), p.rotation()));
                    for (SpawnPlacement s : l.getSpawns()) {
                        if (s.kind().equals("npc")) w.println(String.format(Locale.ROOT, "npc %s %.1f %.1f %s|%s", s.sprite(), s.x(), s.y(), s.name(), String.join("|", s.lines())));
                        else w.println(String.format(Locale.ROOT, "enemy %s %.1f %.1f", s.sprite(), s.x(), s.y()));
                    }
                }
                i++;
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
}
