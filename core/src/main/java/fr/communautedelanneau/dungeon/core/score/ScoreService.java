package fr.communautedelanneau.dungeon.core.score;

public final class ScoreService {

    private static final int HERO_KILL_POINTS = 100;
    private static final int DEFENSE_BONUS = 200;
    private static final int COST_DIVISOR = 2;

    public int computeScore(WaveResult r, int constructionCost) {
        int score = 0;
        score += HERO_KILL_POINTS * r.heroesKilled();
        score += r.explorationPoints();
        if (!r.treasureReached()) {
            score += DEFENSE_BONUS;
        }
        score -= Math.max(0, constructionCost) / COST_DIVISOR;

        if (score < 0) {
            score = 0;
        }
        if (r.treasureReached()) {
            score = score / 10;
        }
        return score;
    }
}
