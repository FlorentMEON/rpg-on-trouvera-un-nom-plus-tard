package com.labyrinthe.model.persistence;

import java.io.File;
import java.net.JarURLConnection;
import java.net.URL;
import java.util.*;
import java.util.jar.JarEntry;

/** Liste le contenu d'un dossier du classpath (dossier réel ou jar). */
public final class ResourceScanner {
    private ResourceScanner() {}

    /** Noms des enfants directs de dir (ex: "/props"). */
    public static List<String> list(String dir) {
        Set<String> names = new TreeSet<>();
        try {
            URL url = ResourceScanner.class.getResource(dir);
            if (url == null) return new ArrayList<>();
            if (url.getProtocol().equals("file")) {
                String[] f = new File(url.toURI()).list();
                if (f != null) names.addAll(Arrays.asList(f));
            } else if (url.getProtocol().equals("jar")) {
                JarURLConnection c = (JarURLConnection) url.openConnection();
                String prefix = dir.substring(1) + "/";
                for (Enumeration<JarEntry> en = c.getJarFile().entries(); en.hasMoreElements(); ) {
                    String n = en.nextElement().getName();
                    if (n.startsWith(prefix) && n.length() > prefix.length()) {
                        String rest = n.substring(prefix.length());
                        int s = rest.indexOf('/');
                        names.add(s < 0 ? rest : rest.substring(0, s));
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return new ArrayList<>(names);
    }
}
