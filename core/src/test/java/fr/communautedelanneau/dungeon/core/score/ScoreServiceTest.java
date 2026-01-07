package fr.communautedelanneau.dungeon.core.score;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.manager.WaveResult;

class ScoreServiceTest {

    @Test
    void computeScore_rewardsKillsAndExploration() {
        ScoreService s = new ScoreService();
        WaveResult r = new WaveResult(
                3,      // heroesEngaged
                2,      // heroesKilled
                false,  // treasureReached
                10      // explorationPoints
        );

        // 2*100 + 10 = 210
        assertEquals(210, s.computeScore(r));
    }

    @Test
    void computeScore_penalizesTreasureReached() {
        ScoreService s = new ScoreService();
        WaveResult r = new WaveResult(
                3,
                0,
                true,
                50
        );

        // 0 + 50 - 1000 = -950
        assertEquals(-950, s.computeScore(r));
    }
}
