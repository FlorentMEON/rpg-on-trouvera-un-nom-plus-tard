package com.labyrinthe.model.quest;

import java.util.*;

/**
 * Service central pour gérer la progression des quêtes.
 * Il fait le lien entre les définitions (XML) et la progression réelle du joueur.
 */
public class QuestService {
    private static QuestService instance;
    private List<QuestDefinition> allQuests;
    private QuestLog playerLog;

    private QuestService(List<QuestDefinition> quests, QuestLog log) {
        this.allQuests = quests;
        this.playerLog = log;
    }

    public static QuestService getInstance(List<QuestDefinition> quests, QuestLog log) {
        if (instance == null) {
            instance = new QuestService(quests, log);
        }
        return instance;
    }

    /**
     * Met à jour la progression d'une quête spécifique.
     * @param questId L'identifiant de la quête (ex: "herbes_de_mira")
     * @param type Le type d'action (TALK, KILL)
     * @param target La cible (Nom du PNJ ou nom de l'entité)
     */
    public void updateProgress(String questId, TypeObjective type, String target) {
        QuestProgress progress = playerLog.getProgress(questId);

        // Si la quête n'est pas encore commencée/active dans le log, on ne fait rien
        if (progress == null) {
            System.out.println("La quête " + questId + " n'est pas active.");
            return;
        }

        // Trouver la définition de la quête pour vérifier les objectifs
        QuestDefinition def = allQuests.stream()
                .filter(q -> q.getId().equals(questId))
                .findFirst()
                .orElse(null);

        if (def != null) {
            for (int i = 0; i < def.getObjectives().size(); i++) {
                Objective obj = def.getObjectives().get(i);

                // Vérifier si l'objectif correspond au type et à la cible
                if (obj.getType() == type && obj.getCible().equalsIgnoreCase(target)) {
                    progress.incrementCounter(i); // Incrémente le compteur pour cet objectif précis
                    System.out.println("Progression mise à jour : " + obj.getQuantite() + " / " + obj.getQuantite());

                    // Vérifier si l'objectif est terminé
                    if (progress.getCounter(i) >= obj.getQuantite()) {
                        System.out.println("Objectif complété !");
                        checkQuestCompletion(def, progress);
                    }
                }
            }
        }
    }

    private void checkQuestCompletion(QuestDefinition def, QuestProgress progress) {
        boolean allDone = true;
        for (int i = 0; i < def.getObjectives().size(); i++) {
            if (progress.getCounter(i) < def.getObjectives().get(i).getQuantite()) {
                allDone = false;
                break;
            }
        }

        if (allDone) {
            System.out.println("Félicitations ! La quête '" + def.getTitle() + "' est terminée.");
            // Ici, vous pourriez déclencher des récompenses ou des événements spéciaux
        }
    }
}
