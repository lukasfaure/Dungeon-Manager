package fr.communautedelanneau.dungeon.core.score;

public final class ScoreService {

    public int computeScore(WaveResult r) {
        int base = 0;
        base += 100 * r.heroesKilled();
        base += r.explorationPoints();
        if (r.treasureReached()) {
            return Math.max(0, base / 10);
        }
        return base;
    }
}
