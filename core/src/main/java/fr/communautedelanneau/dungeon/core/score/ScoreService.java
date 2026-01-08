package fr.communautedelanneau.dungeon.core.score;

public final class ScoreService {

    public int computeScore(WaveResult r) {
        int score = 0;
        score += 100 * r.heroesKilled();
        score += r.explorationPoints();
        if (r.treasureReached()) score -= 1000;
        return score;
    }
}
