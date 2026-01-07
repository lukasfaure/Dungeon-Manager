# IA_USAGE 

## Interaction #1

**Date :** 05-01-2026  
**Outil :** ChatGPT (GPT-5.2)  

### Contexte
Nous devions vérifier l'architecture que nous avions dessiné sur un tableau.

### Prompt
*Après avoir envoyé une photo du tableau*
"Peut-tu vérifier si notre architecture est bonne et sinon, donne nous des posssibiltés d'améliorations ?"

### Réponse de l’IA (résumé)
- commentaires sur notre architectures (avantages, inconvénients)
- ajout de classes avec leurs attributs méthodes
- modifications de nos classes dessinées
 
### Décision / esprit critique
- ✅ Conservé : ajout de certaines classes que l'on jugeait utile pour la suite
- ✏️ Adapté : modification de noms de méthodes/attributs
- ❌ Rejeté : méthodes et attributs de certaines classes inutiles

### Remarques
L’IA proposait un diagramme de classe intéressant mais complexe à ce niveau du projet. Nous avons décidé de garder certaines parties que l'on jugeait intéressantes en les modifiant pour correspondre au projet. 

## Interaction #2

**Date :** 06-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Nous hésitions sur la manière d’appliquer les effets (pièges, trésor) lors du déplacement des héros, sans introduire de conditions multiples dans la simulation.

### Prompt
"Quel patron de conception serait adapté pour appliquer les effets lorsqu’un héros entre sur une case, sans utiliser de if/switch ?"

### Réponse de l’IA (résumé)
- proposition d’utiliser le patron **Visitor** ;
- explication du rôle des visiteurs et des méthodes `accept` ;
- exemple d’application des dégâts via un `TileVisitor`.

### Décision / esprit critique
- ✅ Conservé : le principe du Visitor pour l’application des effets
- ✏️ Adapté : signatures des méthodes pour correspondre à notre modèle (`Hero`, `Cell`)
- ❌ Rejeté : implémentation trop générique et non alignée avec notre UML

### Remarques
Le patron Visitor a été retenu car il permet de centraliser les règles d’interaction sans complexifier la boucle de simulation.

## Interaction #3

**Date :** 06-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Nous devions organiser la création des héros sans disperser les appels à `new` dans le moteur de jeu.

### Prompt
"Comment organiser la création des héros et des tuiles en respectant les principes GRASP et le faible couplage ?"

### Réponse de l’IA (résumé)
- explication du principe **GRASP Creator** ;
- proposition de factories dédiées (`HeroCreator`, `TileCreator`) ;
- exemple d’implémentation du pattern Factory Method.

### Décision / esprit critique
- ✅ Conservé : le principe de factories pour centraliser la création
- ✏️ Adapté : utilisation de creators spécialisés par type de héros
- ❌ Rejeté : une factory unique reposant sur de nombreux `switch`

### Remarques
La création des entités a été externalisée afin d’améliorer la lisibilité, le faible couplage et la testabilité du moteur.

## Interaction #4

**Date :** 06-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Nous rencontrions des difficultés pour configurer Maven et exécuter les tests unitaires dans un projet multi-modules sous Windows.

### Prompt
"Comment lancer des tests unitaires dans un projet Maven multi-modules et corriger les erreurs liées au PATH et à JAVA_HOME sous Windows ?"

### Réponse de l’IA (résumé)
- explication des erreurs `mvn not recognized` et `JAVA_HOME not found` ;
- aide à la configuration de l’environnement Java et Maven ;
- commandes Maven spécifiques pour cibler un module (`-pl core`).

### Décision / esprit critique
- ✅ Conservé : les commandes Maven adaptées au projet multi-modules
- ✏️ Adapté : ajout d’instructions claires dans le README pour lancer les test
- ❌ Rejeté : solutions dépendant d’outils non utilisés par l’équipe

### Remarques
Cette interaction a permis de documenter précisément la procédure de lancement des tests pour tous les membres du groupe.

## Interaction #5

**Date :** 06-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Nous souhaitions mettre à jour les interfaces utilisateur (TUI et Web) lors des changements d’état du jeu, sans créer de dépendance directe avec le moteur.

### Prompt
"Comment notifier les interfaces utilisateur des changements d’état du moteur sans augmenter le couplage ?"

### Réponse de l’IA (résumé)
- proposition d’utiliser le patron **Observer** ;
- description des rôles de Subject et Observer ;
- exemples d’événements métier (déplacement, dégâts, fin de vague).

### Décision / esprit critique
- ✅ Conservé : l’utilisation du patron Observer pour la communication `core → UI`
- ✏️ Adapté : définition d’un ensemble minimal d’événements métier
- ❌ Rejeté : implémentations trop complexes pour le périmètre du projet

### Remarques
Le patron Observer a été ajouté à l’ADR afin de justifier formellement le découplage entre le moteur et les interfaces.

## Interaction #6

**Date :** 06-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Nous nous interrogions sur le niveau de couplage entre les classes `Hero` et `Cell` dans le modèle de domaine.

### Prompt
"Notre couplage entre Hero et Cell est-il acceptable et comment pourrait-on le réduire ?"

### Réponse de l’IA (résumé)
- analyse du couplage bidirectionnel existant ;
- proposition d’introduire une interface générique (`Occupant`) ;
- alternative basée sur un médiateur (`DungeonManager`).

### Décision / esprit critique
- ✅ Conservé : l’introduction de l’interface `Occupant` pour réduire le couplage
- ✏️ Adapté : conservation temporaire de `moveTo` pour simplifier l’IA
- ❌ Rejeté : refonte complète avec médiateur (trop coûteuse en temps)

### Remarques
Nous avons choisi un compromis entre qualité architecturale et contraintes temporelles, en documentant clairement les alternatives possibles.

## Interaction #7

**Date :** 07-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Nous devions écrire des tests unitaires pour les commandes de la TUI (`HelpCommand`, `UnknownCommand`, `QuitCommand`, `PlaceCommand`, `RemoveCommand`, `AddMonsterCommand`, `ShowCommand`) sans utiliser Mockito, tout en restant cohérents avec l’architecture existante.

### Prompt
"fais moi des test pour chaque command"

### Réponse de l’IA (résumé)
- proposition de tests **JUnit 5** pour chaque commande ;
- création d’un helper `TestConsole` pour capturer `System.out` ;
- tests de parsing via les méthodes `from(...)` (Place/Remove/AddMonster) ;
- `QuitCommand` testé sans Mockito via un fake/stub ;
- `ShowCommand` testé en **smoke test** (`assertDoesNotThrow`) à cause des dépendances à des singletons/statiques.

### Décision / esprit critique
- ✅ Conservé : `TestConsole` + tests de parsing et tests des sorties console (Help/Unknown/erreurs)
- ✏️ Adapté : test de `QuitCommand` selon la structure réelle de `TuiController` (final / overridable / port)
- ❌ Rejeté : vérifications fines sur `ShowCommand` (impossible sans refactor ou mocking de statics)

### Remarques
Nous avons volontairement gardé des tests simples et robustes, compatibles avec notre choix “pas de Mockito”. Le smoke test sur `ShowCommand` a ensuite révélé un problème de compilation dans `core`, ce qui a confirmé l’utilité des tests.

---

## Interaction #8

**Date :** 07-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Les imports `org.junit` étaient introuvables lors de la compilation des tests : JUnit n’était pas configuré dans le module Maven concerné (TUI).

### Prompt
"il trouve pas le package org.junit"

### Réponse de l’IA (résumé)
- ajout de la dépendance Maven **JUnit 5** (`org.junit.jupiter:junit-jupiter`) avec `scope=test` ;
- ajout / mise à jour de `maven-surefire-plugin` pour exécuter les tests ;
- vérifications : structure `src/test/java`, imports `org.junit.jupiter.api.Test`, commande `mvn clean test`.

### Décision / esprit critique
- ✅ Conservé : configuration JUnit 5 + Surefire côté Maven (exécution reproductible)
- ✏️ Adapté : intégration dans le bon module (`tui`) selon notre multi-modules
- ❌ Rejeté : solutions dépendant uniquement de l’IDE (non reproductibles en CI)

### Remarques
Cette interaction a permis d’avoir une configuration test fiable, indépendamment de l’environnement (Windows/Linux) et de l’IDE utilisé.

---

## Interaction #9

**Date :** 07-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Nous avions un `git push` rejeté avec `non-fast-forward` sur la branche `feat/tui-shell` : la branche distante contenait des commits supplémentaires (divergence), et nous avions aussi des modifications locales non commitées.

### Prompt
Copie du message Git :
"Updates were rejected because the tip of your current branch is behind its remote counterpart..."

### Réponse de l’IA (résumé)
- explication du `non-fast-forward` (branche distante en avance) ;
- procédure recommandée : commit ou stash → `git pull --rebase` → push ;
- mise en garde contre `git push --force` en contexte équipe.

### Décision / esprit critique
- ✅ Conservé : workflow “commit propre” puis `pull --rebase` (historique linéaire)
- ✏️ Adapté : ordre exact des commandes en PowerShell Windows
- ❌ Rejeté : `git push --force` sans précaution (risque d’écraser le travail des autres)

### Remarques
Le rebase a été privilégié car il garde un historique lisible et cohérent avec une collaboration par branches de features.

---

## Interaction #10

**Date :** 07-01-2026  
**Outil :** ChatGPT (GPT-5.2)

### Contexte
Sur Windows, le renommage “uniquement par la casse” n’était pas correctement pris en compte par Git, ce qui empêchait de corriger proprement les fichiers `Tile` (`Entrytile.java` vs `EntryTile.java`, etc.).

### Prompt
"envoie les commandes pour tous les type de triles"

### Réponse de l’IA (résumé)
- proposition de renommage en deux étapes pour chaque fichier :
  `X.java → X_TMP.java → X.java` ;
- alternative : réindexation forcée (`git rm --cached` puis `git add`) ;
- explication du problème Windows (case-insensitive) vs CI/Linux (case-sensitive).

### Décision / esprit critique
- ✅ Conservé : stratégie “rename en deux temps” pour forcer Git à voir le changement de casse
- ✏️ Adapté : commandes copiables PowerShell avec backticks
- ❌ Rejeté : renommer uniquement via l’explorateur Windows (pas traçable et souvent inefficace)

### Remarques
Ce point est important pour garantir la compilation en environnement Linux (GitLab CI), même si Windows masque le problème.

---
