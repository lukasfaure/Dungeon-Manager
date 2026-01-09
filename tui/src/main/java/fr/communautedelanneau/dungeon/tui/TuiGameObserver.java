package fr.communautedelanneau.dungeon.tui;

import fr.communautedelanneau.dungeon.core.app.GameObserver;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class TuiGameObserver implements GameObserver {
    @Override
    public void onWaveStarted() {
        System.out.println(Ansi.CYAN + "--- VAGUE DÉMARRÉE ---" + Ansi.RESET);
    }

    @Override
    public void onWaveEnded(WaveSummary summary) {
        if (summary == null) {
            return;
        }
        System.out.println(Ansi.CYAN + "---*** RÉSULTAT DE LA VAGUE ***---" + Ansi.RESET);
        System.out.println(Ansi.GOLD + "Héros engagés : " + Ansi.RESET + summary.result().heroesEngaged());
        System.out.println(Ansi.GOLD + "Héros tués : " + Ansi.RESET + summary.result().heroesKilled());
        System.out.println(Ansi.GOLD + "Trésor atteint : " + Ansi.RESET + (summary.result().treasureReached() ? "OUI" : "NON"));
        System.out.println(Ansi.GOLD + "Score de la vague : " + Ansi.RESET + summary.score());
    }

    @Override
    public void onTurnPlayed() {
        // volontairement silencieux
    }

    @Override
    public void onGameStateChanged() {
        // volontairement silencieux
    }
}
