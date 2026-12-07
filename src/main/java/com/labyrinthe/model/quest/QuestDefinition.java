package com.labyrinthe.model.quest;

import java.util.List;

public class QuestDefinition {
    private IdQuest id;
    private String titre;
    private String description;
    private String requirement;
    private List<Objective> objectiveList;
    private String rewards;
}
