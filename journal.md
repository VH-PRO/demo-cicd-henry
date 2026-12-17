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


## TP 09 — Image Docker vers GHCR

### Étape 4 — Cache Docker local

#### Build après modification de App.java

```text
#6 [build 1/6] FROM docker.io/library/maven:3.9-eclipse-temurin-25
#6 DONE 0.1s
#8 [build 2/6] WORKDIR /app
#8 CACHED
#9 [build 3/6] COPY pom.xml .
#9 CACHED
#10 [build 4/6] RUN mvn -B dependency:go-offline
#10 CACHED
#11 [build 5/6] COPY src ./src
#11 DONE 0.1s
#12 [build 6/6] RUN mvn -B clean package -DskipTests
#12 DONE 5.7s
```


#### Build après modification du pom.xml

```text
#6 [build 1/6] FROM docker.io/library/maven:3.9-eclipse-temurin-25
#6 DONE 0.1s
#8 [build 2/6] WORKDIR /app
#8 CACHED
#9 [build 3/6] COPY pom.xml .
#9 DONE 0.1s
#10 [build 4/6] RUN mvn -B dependency:go-offline
#10 DONE 38.9s
#11 [build 5/6] COPY src ./src
#11 DONE 0.1s
#12 [build 6/6] RUN mvn -B clean package -DskipTests
#12 DONE 5.2s
```

Prédiction : je pensais que FROM maven serait la première instruction invalidée. En réalité, c'est COPY pom.xml.
Lorsqu'une instruction ou le contenu d'un fichier copié change, sa couche et les couches suivantes du même étage sont reconstruites.
Placer le téléchargement des dépendances avant la copie des sources permet donc d'économiser du temps de construction.



```text
#8 importing cache manifest from gha:2045288391976248488
#8 DONE 0.3s

#9 [build 2/6] WORKDIR /app
#9 CACHED

#10 [build 3/6] COPY pom.xml .
#10 CACHED

#11 [build 4/6] RUN mvn -B dependency:go-offline
#11 CACHED

#12 [build 5/6] COPY src ./src
#12 DONE 3.7s

#13 [build 6/6] RUN mvn -B clean package -DskipTests
#13 DONE 5.7s

#18 exporting to GitHub Actions Cache
#18 DONE 3.9s
```

Résultat : ma prédiction est confirmée, les couches précédant COPY src sont réutilisées.
Le cache distant permet de conserver les couches Docker entre deux runners GitHub Actions distincts.