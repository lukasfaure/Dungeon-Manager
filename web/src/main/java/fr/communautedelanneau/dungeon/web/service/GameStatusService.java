package fr.communautedelanneau.dungeon.web.service;

import java.util.ArrayList;
import java.util.List;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.score.ScoreService;
import fr.communautedelanneau.dungeon.core.app.BudgetBonusCalculator;
import fr.communautedelanneau.dungeon.web.dto.ActorDto;
import fr.communautedelanneau.dungeon.web.dto.StatusDto;

public final class GameStatusService {
    private final ScoreService scoreService = new ScoreService();
    private final BudgetBonusCalculator bonusCalculator = new BudgetBonusCalculator();

    public StatusDto buildStatus(GameFacade facade) {
        var dungeon = facade.dungeon();
        Grid grid = dungeon.grid();
        List<ActorDto> heroes = new ArrayList<>();
        List<ActorDto> monsters = new ArrayList<>();

        for (int y = 0; y < grid.height(); y++) {
            for (int x = 0; x < grid.width(); x++) {
                Cell cell = grid.cellAt(new Position(x, y));
                var occ = cell.getOccupant();
                if (occ instanceof Hero hero) {
                    heroes.add(new ActorDto(hero.type(), hero.getHp(), x, y));
                }
                Monster monster = cell.getMonsters();
                if (monster != null) {
                    monsters.add(new ActorDto(monster.type(), monster.getHp(), x, y));
                }
            }
        }

        var waveEditor = facade.waveEditor();
        var manager = waveEditor.getWaveManager();
        var history = waveEditor.getScoreHistory();
        var lastSummary = history.getLastSummary();
        int lastScore = lastSummary != null ? lastSummary.score() : 0;
        int lastHeroesKilled = lastSummary != null ? lastSummary.result().heroesKilled() : 0;
        int lastBudgetBonus = bonusCalculator.calculateBonus(lastSummary);
        int totalScore = history.getTotalScore();
        boolean treasureReached = manager.treasureReached();
        if (manager.isWaveEmpty() && lastSummary != null) {
            treasureReached = lastSummary.result().treasureReached();
        }
        int currentScore;
        if (manager.isWaveEmpty()) {
            currentScore = lastScore;
        } else {
            var snapshot = manager.currentResultSnapshot();
            currentScore = scoreService.computeScore(snapshot, facade.editor().constructionCost());
        }

        return new StatusDto(
            facade.editor().budgetManager().remaining(),
            waveEditor.getCurrentLevel(),
            manager.getWaitingQueueSize(),
            manager.isWaveEmpty(),
            facade.canEdit(),
            treasureReached,
            heroes,
            monsters,
            lastScore,
            lastHeroesKilled,
            lastBudgetBonus,
            totalScore,
            currentScore
        );
    }
}
