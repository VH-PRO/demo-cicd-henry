| Run     | Heure       | Durée | Lien du run |
| ------- | ----------- | ----- | ----------- |
| prévu   | À compléter | 30 s  | —           |
| 1er run | À compléter | 25 s  | À compléter |
| 2e run  | À compléter | 13 s  | À compléter |

- Premier run : `maven cache is not found`
- Deuxième run : `Cache restored successfully`
- Diagnostic : la restauration du cache Maven évite le téléchargement des dépendances, réduisant la durée du job de 25 à 13 secondes.

### Étape 7 — Incompatibilité JDK

- Prédiction : seul build (25) réussira. Prédiction confirmée.
- Erreur : `Fatal error compiling: error: release version 25 not supported`
- Cause : le compilateur Java 21 ne supporte pas la compilation vers Java 25.


### Étape 10 — Publication sans fichier

- Prédiction : le job restera vert, mais aucun artifact ne sera publié.
- Log : `Warning: No files were found with the provided path: dossier-inexistant/*.jar. No artifacts will be uploaded.`
- Diagnostic : sans fichier correspondant, le comportement par défaut `warn` génère un avertissement sans faire échouer le job.