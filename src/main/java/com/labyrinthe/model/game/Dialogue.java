package com.labyrinthe.model.game;

import java.util.List;

/** Dialogue en cours avec effet "machine à écrire". */
public class Dialogue {
    private static final double CHARS_PER_TICK = 0.7;
    private final String speaker;
    private final List<String> lines;
    private int index;
    private double typed;

    public Dialogue(String speaker, List<String> lines) {
        this.speaker = speaker; this.lines = lines.isEmpty() ? List.of("...") : lines;
    }
    public String getSpeaker() { return speaker; }
    public String getCurrentLine() { return lines.get(index); }
    public String getVisibleText() { return getCurrentLine().substring(0, Math.min(getCurrentLine().length(), (int) typed)); }
    public boolean isLineComplete() { return typed >= getCurrentLine().length(); }
    public void tick() { if (!isLineComplete()) typed += CHARS_PER_TICK; }
    /** Premier appui : affiche toute la ligne ; ensuite passe à la suivante. Retourne false à la fin. */
    public boolean advance() {
        if (!isLineComplete()) { typed = getCurrentLine().length(); return true; }
        if (index + 1 < lines.size()) { index++; typed = 0; return true; }
        return false;
    }
}
