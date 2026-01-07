package fr.communautedelanneau.dungeon.core.score;

import fr.communautedelanneau.dungeon.core.model.manager.WaveResult;


public final class ScoreService {

    public int computeScore(WaveResult r) {
        int score = 0;

        score += 100 * r.heroesKilled();
        if (r.treasureReached()) score -= 1000;
        // récompense la résistance (plus les héros marchent, plus c'est “bien défendu”)
        score += r.explorationPoints();

        return score;
    }
}
