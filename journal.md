| Run     | Heure       | Durée | Lien du run |
| ------- | ----------- | ----- | ----------- |
| prévu   | À compléter | 30 s  | —           |
| 1er run | À compléter | 25 s  | À compléter |
| 2e run  | À compléter | 13 s  | À compléter |

- Premier run : `maven cache is not found`
- Deuxième run : `Cache restored successfully`
- Diagnostic : la restauration du cache Maven évite le téléchargement des dépendances, réduisant la durée du job de 25 à 13 secondes.

- Prédiction : seul build (25) réussira, car le compilateur Java 21 ne peut pas cibler Java 25.