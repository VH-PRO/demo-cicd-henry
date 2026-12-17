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








## TP 08

### Étape 7 — Couverture JaCoCo

- Prédiction : le build échouera avec le seuil de 80 %. La méthode nextPatch() n'est appelée par aucun de nos tests actuels.

- Résultat : prédiction confirmée, la couverture atteint seulement 75 %.
- Log : `[WARNING] Rule violated for class org.sebsy.cicd.Version: instructions covered ratio is 0.75, but expected minimum is 0.80

### Étape 12 — Diagnostic SpotBugs

- Log : `[ERROR] High: Comparison of String parameter using == or != in org.sebsy.cicd.Version.sameVersion(String, String) [org.sebsy.cicd.Version] At Version.java:[line 65] ES_COMPARING_PARAMETER_STRING_WITH_EQ`
- Lien du run : https://github.com/VH-PRO/demo-cicd-henry/actions/runs/50028556842/job/154220046302?pr=3
- Diagnostic : l'opérateur == compare les références des chaînes de caractères plutôt que leur contenu.

### Étape 18 — Protection de la branche main

- Action : suppression du test next_patch_increments_only_patch.
- Verdict local : BUILD FAILURE, couverture de 73 % pour un seuil de 80 %.
- Log : `[WARNING] Rule violated for class org.sebsy.cicd.Version: instructions covered ratio is 0.73, but expected minimum is 0.80`
- Verdict GitHub : les deux checks obligatoires échouent.
- Message de blocage : `Merging is blocked due to failing merge requirements`


### Extension optionnelle — Spotless

- Prédiction : une accolade mal placée provoquera un échec dès la phase validate.
- Résultat : BUILD FAILURE en 2,833 secondes.
- Log : `The following files had format violations:`
- Diagnostic : aucun test n'a été exécuté, car Spotless intervient
  pendant validate, avant les phases compile et test.


### Extension optionnelle — SonarQube Cloud

- JaCoCo : 80,95 % des instructions de la classe Version
  sont couvertes, le seuil de 80 % est respecté.
- SonarQube : 0 % de couverture du code nouveau.
- Quality Gate : Passed, car le changement comporte
  moins de 20 nouvelles lignes.

Pour effectuer une mesure équivalente, jacoco:check
devrait connaître les lignes ajoutées ou modifiées par
rapport à une référence Git et les croiser avec les
données de couverture correspondantes.