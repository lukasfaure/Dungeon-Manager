# UML

Diagrammes UML (PlantUML) du projet.

- Diagramme complet (core + web + tui) : `docs/uml/full-diagram.puml`
- Séquence démarrage vague (web) : `docs/uml/web-wave-start-sequence.puml`
- Séquence placement mur (tui) : `docs/uml/tui-place-wall-sequence.puml`

## Génération (exemples)
- Avec PlantUML installé : `plantuml class-diagram.puml`
- Avec un jar PlantUML : `java -jar plantuml.jar -tpng class-diagram.puml`
- Diagramme complet : `java -jar plantuml.jar -tsvg full-diagram.puml`
- Séquences : `java -jar plantuml.jar -tsvg web-wave-start-sequence.puml` / `java -jar plantuml.jar -tsvg tui-place-wall-sequence.puml`
