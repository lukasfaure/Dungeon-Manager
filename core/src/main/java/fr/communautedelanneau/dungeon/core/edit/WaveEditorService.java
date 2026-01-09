package fr.communautedelanneau.dungeon.core.edit;

import java.util.ArrayDeque;
import java.util.List;
import fr.communautedelanneau.dungeon.core.ai.BfsStrategy;
import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.ai.MoveStrategyRegistry;
import fr.communautedelanneau.dungeon.core.ai.MoveStrategy;
import fr.communautedelanneau.dungeon.core.factory.hero.AragornCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.GandalfCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.GimliCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.HeroCreator;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.manager.CombatManager;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;
import fr.communautedelanneau.dungeon.core.model.manager.WaveManager;
import fr.communautedelanneau.dungeon.core.score.ScoreHistory;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;
import fr.communautedelanneau.dungeon.core.utils.Ansi;

/**
 * Service agrégateur pour la gestion des vagues.
 * Délègue à WavePreparationService et WaveSimulationService.
 */
public class WaveEditorService {
    private Dungeon dungeon;
    private WavePreparationService preparationService;
    private WaveSimulationService simulationService;
    private CombatManager combatManager;
    private MoveManager moveManager;
    private HeroAiService aiService;

    public WaveEditorService(Dungeon dungeon) {
        CombatManager combatManager = new CombatManager(dungeon);
        MoveManager moveManager = new MoveManager(dungeon);
        HeroAiService aiService = new HeroAiService(dungeon, moveManager, new BfsStrategy());
        HeroCreator aragornCreator = new AragornCreator();
        HeroCreator gimliCreator = new GimliCreator();
        HeroCreator gandalfCreator = new GandalfCreator();
        init(dungeon, combatManager, moveManager, aiService, aragornCreator, gimliCreator, gandalfCreator);
    }

    public WaveEditorService(Dungeon dungeon,
                             CombatManager combatManager,
                             MoveManager moveManager,
                             HeroAiService aiService,
                             HeroCreator aragornCreator,
                             HeroCreator gimliCreator,
                             HeroCreator gandalfCreator) {
        init(dungeon, combatManager, moveManager, aiService, aragornCreator, gimliCreator, gandalfCreator);
    }

    private void init(Dungeon dungeon,
                      CombatManager combatManager,
                      MoveManager moveManager,
                      HeroAiService aiService,
                      HeroCreator aragornCreator,
                      HeroCreator gimliCreator,
                      HeroCreator gandalfCreator) {
        this.dungeon = dungeon;
        this.combatManager = combatManager;
        this.moveManager = moveManager;
        this.aiService = aiService;
        
        MoveStrategyRegistry strategyRegistry = new MoveStrategyRegistry();
        this.preparationService = new WavePreparationService(
            dungeon, strategyRegistry, aragornCreator, gimliCreator, gandalfCreator);
        
        this.simulationService = new WaveSimulationService(
            dungeon, aiService, combatManager, moveManager);
    }
    /**
     * Prépare une vague par défaut selon le niveau choisi.
     * Niveau 1 -> 3 héros (Aragorn, Gimli, Gandalf)
     * Niveau 2 -> 6 héros (2 x chaque), etc.
     */
    public void setDungeon(Dungeon dungeon) {
        this.dungeon = dungeon;
    }

    public EditResult setStrategy(String name) {
        EditResult result = preparationService.setStrategy(name);
        if (result.success) {
            // Recréer aiService avec la nouvelle stratégie
            MoveStrategy strategy = preparationService.getCurrentStrategy();
            this.aiService = new HeroAiService(dungeon, moveManager, strategy);
            this.simulationService = new WaveSimulationService(
                dungeon, aiService, combatManager, moveManager);
        }
        return result;
    }

    public String getStrategyName() {
        return preparationService.getStrategyName();
    }

    public List<String> getAvailableStrategies() {
        return preparationService.getAvailableStrategies();
    }

    public boolean prepareLevelWave(int level) {
        return preparationService.prepareLevelWave(level);
    }
    private boolean isTreasureReachable() {
    Position start = dungeon.entry();
    Position goal = dungeon.treasure();
    var grid = dungeon.grid();

    boolean[][] visited = new boolean[grid.height()][grid.width()];
    ArrayDeque<Position> q = new ArrayDeque<>();

    // Si la case d’entrée ou la case trésor n’est pas walkable, aucun chemin
    if (!grid.cellAt(start).getTile().isWalkable()) return false;
    if (!grid.cellAt(goal).getTile().isWalkable()) return false;

    q.add(start);
    visited[start.y()][start.x()] = true;

    while (!q.isEmpty()) {
        Position p = q.removeFirst();
        if (p.equals(goal)) return true;

        int x = p.x();
        int y = p.y();

        // 4-voisins
        if (x > 0) tryVisit(x - 1, y, grid, visited, q);
        if (x < grid.width() - 1) tryVisit(x + 1, y, grid, visited, q);
        if (y > 0) tryVisit(x, y - 1, grid, visited, q);
        if (y < grid.height() - 1) tryVisit(x, y + 1, grid, visited, q);
    }

    return false;
}

    private void tryVisit(int x, int y,
                      fr.communautedelanneau.dungeon.core.model.Grid grid,
                      boolean[][] visited,
                      ArrayDeque<Position> q) {
        if (visited[y][x]) return;
        Position n = new Position(x, y);
        if (!grid.cellAt(n).getTile().isWalkable()) return;

        visited[y][x] = true;
        q.addLast(n);
    }
    /*
    on valide le brouillon et crée la vague dans le manager
     */
    public EditResult createWave() {
        if (preparationService.getCurrentWave().isEmpty()) {
            return new EditResult("La vague est vide.", false);
        }
        if (!isTreasureReachable()) {
            return new EditResult("Impossible de lancer la vague : le trésor est inaccessible depuis l'entrée.", false);
        }
        simulationService.addHeroesToWave(preparationService.getCurrentWave());
        preparationService.clearCurrentWave();
        return new EditResult("Vague validée et prête à entrer.", true);
    }

    public EditResult startNewWave() {
        boolean prepared = prepareLevelWave(preparationService.getCurrentLevel() + 1);
        if (!prepared) {
            return new EditResult("Le niveau doit être supérieur à 0.", false);
        }
        EditResult created = createWave();
        if (created.success) {
            preparationService.incrementLevel();
        }
        return created;
    }

    public WaveSummary checkAndProgress(int constructionCost) {
        return simulationService.checkAndProgress(constructionCost);
    }

    public void playNextTurn() {
        simulationService.playTurn();
    }
    
    public boolean tryStartNewWave() {
        int before = simulationService.getWaveManager().getWaitingQueueSize();
        startNewWave();
        return simulationService.getWaveManager().getWaitingQueueSize() > before;
    }

    public fr.communautedelanneau.dungeon.core.model.events.GameEvent consumeLastEvent() {
        return simulationService.consumeLastEvent();
    }

    public void reset() {
        preparationService.clearCurrentWave();
        simulationService.reset();
        preparationService.setCurrentLevel(0);
    }

    public void abortWave() {
        preparationService.clearCurrentWave();
        simulationService.reset();
    }
    
    public boolean isWaveRunning() {
        return simulationService.isWaveRunning();
    }

    public WaveManager getWaveManager() {
        return simulationService.getWaveManager();
    }
    
    public CombatManager getCombatManager() {
        return combatManager;
    }
    
    public int getCurrentLevel() {
        return preparationService.getCurrentLevel();
    }

    public void setCurrentLevel(int level) {
        preparationService.setCurrentLevel(level);
    }
    
    public ScoreHistory getScoreHistory() {
        return simulationService.getScoreHistory();
    }
    
}
