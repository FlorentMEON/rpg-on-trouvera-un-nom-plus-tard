# Labyrinthe – RPG JavaFX (MVC)

Lancer : `mvn javafx:run`  (Java 17+, JavaFX 21 téléchargé par Maven)

## Commandes
| Action | Touches |
|---|---|
| Déplacement | Z Q S D / W A / flèches |
| Interagir / avancer un dialogue | E, Espace ou Entrée |
| Pause | Échap |

Éditeur : clic = poser, glisser = peindre, clic droit = effacer un prop, `R` = tourner le prop,
Ctrl+Z / Ctrl+Y = annuler / refaire, Ctrl+S = sauvegarder (dossier `maps/`), Ctrl+molette = zoom.

## Ajouter du contenu (dossier `src/main/resources`)
* **Prop 3D** : créer `props/<id>/` avec un `.obj` (+ `.mtl`, textures) et un `prop.properties` :
  `name, model, hitboxWidth, hitboxDepth, solid, scale, icon (png) ou color, interact (lignes séparées par |)`.
  Convention d'export (Blender) : Y vers le haut, l'avant du modèle vers +Z, 1 unité = 1 case.
  Il apparaît tout seul dans l'éditeur.
* **Sprite** : `sprites/<id>.png`, planche de 3 colonnes (pas gauche / repos / pas droit) x 4 lignes (bas, gauche, droite, haut).
* **Tuile** : `textures/tiles/<nomdelaclasse>.png` + une classe dans `model.world` ajoutée à `CaseRegistry`.
* **Carte** : fichier `.laby` (texte) ; PNJ : `npc <sprite> <x> <y> Nom|ligne1|ligne2`, ennemi : `enemy <sprite> <x> <y>`.

`python3 tools/generate_assets.py` régénère les ressources de démonstration.
Si les faces des modèles semblent inversées, passer `GraphicSettings.FLIP_WINDING` à `true`.
