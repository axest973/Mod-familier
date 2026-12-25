# Familiers Mythiques

Mod Fabric pour Minecraft 26.1.2 (Java 25, Fabric API requise). Un familier légendaire par joueur, choisi une seule fois.

## Modifier l'équilibrage

| Quoi | Fichier |
| --- | --- |
| Vie, dégâts, vitesse, recharge de chaque familier | `Espece.java` |
| Expérience et force de chaque stade | `Stade.java` |
| Paliers d'affection et bonus | `Affection.java` |
| Effet des compétences actives | `Competences.java` |
| Bonus passifs, repas, caresses, repos | `Gestion.java` |
| Nourriture | `data/familiers_mythiques/tags/item/nourriture/` |
| Modèles, textures, textes, recettes | `tools/generer_ressources.py` |

## Commandes (opérateurs)

- `/familier reinitialiser <joueur>`
- `/familier xp <joueur> <points>`
- `/familier affection <joueur> <points>`

## Compiler

`./gradlew build` avec un JDK 25. Le .jar est dans `build/libs`. À chaque envoi sur GitHub, la compilation et les
tests en jeu se lancent seuls ; leurs résultats arrivent dans la branche `resultats`.
