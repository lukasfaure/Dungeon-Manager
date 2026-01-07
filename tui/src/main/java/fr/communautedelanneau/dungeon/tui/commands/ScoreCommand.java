package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;

public class ScoreCommand implements Command {

    @Override
    public void execute() {
        GameFacade facade = GameFacade.getInstance();
        WaveSummary s = facade.waveEditor().getWaveSummary();

        System.out.println("=== SCORE ===");
        System.out.println("Score: " + s.score());
        System.out.println("Heroes killed: " + s.result().heroesKilled());
        System.out.println("Exploration: " + s.result().explorationPoints());
        System.out.println("Treasure reached: " + s.result().treasureReached());
    }
}
