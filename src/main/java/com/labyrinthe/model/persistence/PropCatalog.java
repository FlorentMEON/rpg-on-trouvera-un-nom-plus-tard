package com.labyrinthe.model.persistence;

import com.labyrinthe.model.objects.PropDefinition;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Découvre automatiquement tous les props de /props/&lt;id&gt;/prop.properties. */
public final class PropCatalog {
    private static Map<String, PropDefinition> defs;
    private PropCatalog() {}

    public static synchronized Map<String, PropDefinition> all() {
        if (defs == null) {
            defs = new LinkedHashMap<>();
            for (String id : ResourceScanner.list("/props")) {
                try (InputStream in = PropCatalog.class.getResourceAsStream("/props/" + id + "/prop.properties")) {
                    if (in == null) continue;
                    Properties p = new Properties();
                    p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                    List<String> lines = new ArrayList<>();
                    String it = p.getProperty("interact", "").trim();
                    if (!it.isEmpty()) lines.addAll(Arrays.asList(it.split("\\|")));
                    defs.put(id, new PropDefinition(id, p.getProperty("name", id), p.getProperty("model", id + ".obj"),
                            Double.parseDouble(p.getProperty("hitboxWidth", "1")), Double.parseDouble(p.getProperty("hitboxDepth", "1")),
                            Boolean.parseBoolean(p.getProperty("solid", "true")), Double.parseDouble(p.getProperty("scale", "1")),
                            p.getProperty("icon"), p.getProperty("color", "#888888"), lines));
                } catch (Exception e) { System.err.println("Prop invalide '" + id + "' : " + e); }
            }
        }
        return defs;
    }
    public static PropDefinition get(String id) { return all().get(id); }
}
