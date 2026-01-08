package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.score.ScoreHistory;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;
import java.util.List;

public class ScoreCommand implements Command {

    @Override
    public void execute() {
        var facade = GameFacade.getInstance();
        var history = facade.waveEditor().getScoreHistory();
        List<WaveSummary> summaries = history.getSummaries();

        System.out.println("\n========== TABLEAU DES SCORES ==========");
        if (summaries.isEmpty()) {
            System.out.println("Aucune vague terminée pour le moment.");
        } else {
            for (int i = 0; i < summaries.size(); i++) {
                WaveSummary s = summaries.get(i);
                System.out.printf("Niveau %d | Score: %d | Morts: %d | Trésor: %s%n",
                    (i + 1), 
                    s.score(), 
                    s.result().heroesKilled(),
                    s.result().treasureReached() ? "OUI (Échec)" : "NON (Succès)"
                );
            }
            System.out.println("----------------------------------------");
            System.out.println("SCORE TOTAL : " + history.getTotalScore());
        }
        System.out.println("========================================\n");
    }

    @Override
    public boolean isMutating() {
        return false; //  on ne modifie pas l'état du jeu
    }
}