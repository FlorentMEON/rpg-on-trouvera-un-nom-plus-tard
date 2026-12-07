package com.labyrinthe.model.quest;

public class Quest {
    private IdQuest idQuest;
    private int progress;

    public Quest(IdQuest idQuest, int progress) {
        this.idQuest = idQuest;
        this.progress = progress;
    }
}
