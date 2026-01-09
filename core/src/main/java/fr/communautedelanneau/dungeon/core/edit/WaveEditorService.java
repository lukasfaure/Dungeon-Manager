package fr.communautedelanneau.dungeon.core.edit;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import fr.communautedelanneau.dungeon.core.ai.BfsStrategy;
import fr.communautedelanneau.dungeon.core.ai.DijkstraStrategy;
import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.ai.MoveStrategy;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gandalf;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.manager.CombatManager;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;
import fr.communautedelanneau.dungeon.core.model.manager.WaveManager;
import fr.communautedelanneau.dungeon.core.score.ScoreHistory;
import fr.communautedelanneau.dungeon.core.score.ScoreService;
import fr.communautedelanneau.dungeon.core.score.WaveResult;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;
import fr.communautedelanneau.dungeon.core.utils.Ansi;

public class WaveEditorService {
    private Dungeon dungeon;
    private WaveManager waveManager;
    private final CombatManager combatManager;
    private final MoveManager moveManager;
    private HeroAiService aiService;
    private int currentLevel;
    private String strategyName = "bfs";

    private final ScoreService scoreService = new ScoreService();
    private final ScoreHistory scoreHistory = new ScoreHistory();

    private final List<Hero> currentWave = new ArrayList<>();

    public WaveEditorService(Dungeon dungeon) {
        this.dungeon = dungeon;
        this.combatManager = new CombatManager(dungeon);
        this.moveManager = new MoveManager(dungeon);
        this.aiService = new HeroAiService(dungeon, moveManager, new BfsStrategy());
        this.waveManager = new WaveManager(dungeon, aiService, combatManager);
        this.currentLevel=1;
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
        if (name == null) return new EditResult(Ansi.RED+"Stratégie invalide."+Ansi.RESET, false);
        String normalized = name.trim().toLowerCase();
        MoveStrategy strategy;
        switch (normalized) {
            case "bfs":
                strategy = new BfsStrategy();
                break;
            case "dijkstra":
                strategy = new DijkstraStrategy();
                break;
            default:
                return new EditResult(Ansi.RED+"Stratégie inconnue."+Ansi.RESET, false);
        }
        this.aiService = new HeroAiService(dungeon, moveManager, strategy);
        this.waveManager = new WaveManager(dungeon, aiService, combatManager);
        this.strategyName = normalized;
        return new EditResult(Ansi.GREEN+"Stratégie changée: " + normalized.toUpperCase()+Ansi.RESET, true);
    }

    public String getStrategyName() {
        return strategyName;
    }

    public void prepareLevelWave(int level) {
        if (level <= 0) {
            System.out.println(Ansi.RED+"ERREUR : Le niveau doit être supérieur à 0."+Ansi.RESET);
            return;
        }
        currentWave.clear(); // On vide les préparatifs précédents
        for (int i = 0; i < level; i++) {
            currentWave.add(new Aragorn());
            currentWave.add(new Gimli());
            currentWave.add(new Gandalf());
        }
        System.out.println(Ansi.GOLD+"Vague de niveau " + level + " préparée (" + currentWave.size() + " héros) !!!"+Ansi.RESET);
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
    public boolean createWave() {
        if (currentWave.isEmpty()) {
            System.out.println(Ansi.RED+"ERREUR: La vague est vide !"+Ansi.RESET);
            return false;
        }
        if (!isTreasureReachable()) {
            System.out.println(Ansi.RED+"ERREUR: Impossible de lancer la vague : le trésor est inaccessible depuis l'entrée."+Ansi.RESET);
            System.out.println(Ansi.BLUE+"Conseil : retirez des murs ou ouvrez un chemin, puis réessayez."+Ansi.RESET);
            return false;
    }
        waveManager.addHeroesToWave(new ArrayList<>(currentWave));
        currentWave.clear(); // On vide le brouillon pour la prochaine vague
        //System.out.println("Vague validée et prête à entrer !");
        return true;
    }

    public void startNewWave() {
        System.out.println();
        System.out.println(Ansi.CYAN+"===== "+Ansi.GOLD+"DÉBUT DU NIVEAU " + currentLevel + Ansi.CYAN+ " ====="+Ansi.RESET);
        prepareLevelWave(currentLevel);
        boolean started = createWave();
        if (started) {
            currentLevel++;
        } else {
            System.out.println(Ansi.RED+"La vague n'a pas été lancée. Corrigez le donjon puis relancez."+Ansi.RESET);
        } 
    }

    public void checkAndProgress() {
        if (waveManager.isWaveEmpty() || waveManager.checkTreasureReached()) {
        
            WaveResult result = waveManager.generateResult();
            int waveScore = scoreService.computeScore(result);
            WaveSummary summary = new WaveSummary(result, waveScore);
            scoreHistory.addSummary(summary);
            
            //Affichage
            System.out.println();
            System.out.println(Ansi.CYAN+"======= "+Ansi.GOLD+"RÉSULTAT DE LA VAGUE"+Ansi.CYAN+" ======="+Ansi.RESET);
            System.out.println();
            System.out.println(Ansi.GOLD+"Héros engagés : "+Ansi.RESET + result.heroesEngaged());
            System.out.println(Ansi.GOLD+"Héros tués : "+Ansi.RESET + result.heroesKilled());
            System.out.println(Ansi.GOLD+"Trésor atteint : " +Ansi.RESET+ (result.treasureReached() ? "OUI" : "NON"));
            System.out.println(Ansi.GOLD+"Score de la vague : " +Ansi.RESET+ summary.score());
            System.out.println(Ansi.GOLD+"Score TOTAL : " +Ansi.RESET+ scoreHistory.getTotalScore());
            System.out.println();
            System.out.println(Ansi.CYAN+"===================================="+Ansi.RESET);
            System.out.println();
            waveManager.reset(); 
            
            //niveau suivant
            //System.out.println("Vous pouvez modifier le donjon, puis lancer la prochaine vague avec 'wave'.");

        }
    }

    public void playNextTurn() {
        waveManager.nextTurn();
    }
    public boolean tryStartNewWave() {
        int before = waveManager.getWaitingQueueSize();
        startNewWave();
        return waveManager.getWaitingQueueSize() > before;
    }
    

    public String consumeLastEvent() {
        return waveManager.consumeLastEvent();
    }

    public void reset() {
        currentWave.clear();
        waveManager.reset();
        currentLevel = 1;
    }

    public void abortWave() {
        currentWave.clear();
        waveManager.reset();
    }
    public boolean isWaveRunning() {
        // vague "en cours" s'il reste des héros à jouer OU des héros actifs sur la grille
        return !(waveManager.isWaveEmpty() || waveManager.checkTreasureReached());
    }


    public WaveManager getWaveManager() { return waveManager; }
    public CombatManager getCombatManager() { return combatManager; }
    public int getCurrentLevel() { return currentLevel - 1; }

    public void setCurrentLevel(int level) {
        if (level < 0) level = 0;
        this.currentLevel = level + 1;
    }
    public ScoreHistory getScoreHistory() {return 
        this.scoreHistory;
        }
    
}
