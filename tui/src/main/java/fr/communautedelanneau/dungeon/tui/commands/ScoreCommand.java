package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.score.ScoreHistory;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;
import fr.communautedelanneau.dungeon.tui.render.Ansi;
import java.util.List;

public class ScoreCommand implements Command {

    private final GameFacade facade;

    public ScoreCommand(GameFacade facade) {
        this.facade = facade;
    }

    @Override
    public void execute() {
        var history = facade.waveEditor().getScoreHistory();
        List<WaveSummary> summaries = history.getSummaries();

        System.out.println(Ansi.CYAN + "\n\t============ " + Ansi.GOLD + "TABLEAU DES SCORES" + Ansi.CYAN + " ============" + Ansi.RESET);
        if (summaries.isEmpty()) {
            System.out.println("\t    Aucune vague terminée pour le moment.");
        } else {
            for (int i = 0; i < summaries.size(); i++) {
                WaveSummary s = summaries.get(i);
                System.out.printf(Ansi.GOLD + "\tNiveau" + Ansi.RESET + " %d | " + Ansi.GOLD + "Score:" + Ansi.RESET + " %d | "
                        + Ansi.GOLD + "Morts:" + Ansi.RESET + " %d | " + Ansi.GOLD + "Trésor:" + Ansi.RESET + " %s%n",
                    (i + 1),
                    s.score(),
                    s.result().heroesKilled(),
                    s.result().treasureReached() ? "OUI" : "NON"
                );
            }
            System.out.println(Ansi.CYAN + "\t--------------------------------------------" + Ansi.RESET);
            System.out.println(Ansi.GOLD + "\tSCORE TOTAL : " + Ansi.RESET + history.getTotalScore());
        }
        System.out.println(Ansi.CYAN + "\t============================================\n" + Ansi.RESET);
    }

    @Override
    public boolean isMutating() {
        return false; //  on ne modifie pas l'état du jeu
    }
}
