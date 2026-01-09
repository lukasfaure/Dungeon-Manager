package fr.communautedelanneau.dungeon.core.edit;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.manager.CombatManager;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;
import fr.communautedelanneau.dungeon.core.model.manager.WaveManager;
import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.score.ScoreHistory;
import fr.communautedelanneau.dungeon.core.score.ScoreService;
import fr.communautedelanneau.dungeon.core.score.WaveResult;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;

/**
 * Service responsable de la simulation des vagues.
 * Respecte SRP : simulation uniquement.
 */
public final class WaveSimulationService {
    private final WaveManager waveManager;
    private final ScoreService scoreService;
    private final ScoreHistory scoreHistory;

    public WaveSimulationService(
            Dungeon dungeon,
            HeroAiService aiService,
            CombatManager combatManager,
            MoveManager moveManager) {
        this.waveManager = new WaveManager(dungeon, aiService, combatManager);
        this.scoreService = new ScoreService();
        this.scoreHistory = new ScoreHistory();
    }

    public void addHeroesToWave(java.util.List<fr.communautedelanneau.dungeon.core.model.hero.Hero> heroes) {
        waveManager.addHeroesToWave(heroes);
    }

    public void playTurn() {
        waveManager.nextTurn();
    }

    public WaveSummary checkAndProgress(int constructionCost) {
        if (waveManager.isWaveEmpty() || waveManager.checkTreasureReached()) {
            WaveResult result = waveManager.generateResult();
            int waveScore = scoreService.computeScore(result, constructionCost);
            WaveSummary summary = new WaveSummary(result, waveScore);
            scoreHistory.addSummary(summary);
            waveManager.reset();
            return summary;
        }
        return null;
    }

    public boolean isWaveRunning() {
        return !waveManager.isWaveEmpty() && !waveManager.checkTreasureReached();
    }
    
    public boolean isWaveEmpty() {
        return waveManager.isWaveEmpty();
    }
    
    public boolean checkTreasureReached() {
        return waveManager.checkTreasureReached();
    }

    public void reset() {
        waveManager.reset();
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    public ScoreHistory getScoreHistory() {
        return scoreHistory;
    }

    public fr.communautedelanneau.dungeon.core.model.events.GameEvent consumeLastEvent() {
        return waveManager.consumeLastEvent();
    }
}
