package fr.communautedelanneau.dungeon.core.edit;

import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.ai.BfsStrategy;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.manager.*;
import fr.communautedelanneau.dungeon.core.model.hero.*;
import fr.communautedelanneau.dungeon.core.score.*;

import java.util.ArrayList;
import java.util.List;

public class WaveEditorService {
    private final Dungeon dungeon;
    private final WaveManager waveManager;
    private final CombatManager combatManager;
    private final MoveManager moveManager;
    private final HeroAiService aiService;
    private int currentLevel;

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
    public void prepareLevelWave(int level) {
        if (level <= 0) {
            System.out.println("ERREUR : Le niveau doit être supérieur à 0.");
            return;
        }
        currentWave.clear(); // On vide les préparatifs précédents
        for (int i = 0; i < level; i++) {
            currentWave.add(new Aragorn());
            currentWave.add(new Gimli());
            currentWave.add(new Gandalf());
        }
        System.out.println("Vague de niveau " + level + " préparée (" + currentWave.size() + " héros).");
    }

    /*
    on valide le brouillon et crée la vague dans le manager
     */
    public void createWave() {
        if (currentWave.isEmpty()) {
            System.out.println("ERREUR: La vague est vide !");
            return;
        }
        waveManager.addHeroesToWave(new ArrayList<>(currentWave));
        currentWave.clear(); // On vide le brouillon pour la prochaine vague
        System.out.println("Vague validée et prête à entrer !");
    }

    public void startNewWave() {
        System.out.println("--- DÉBUT DU NIVEAU " + currentLevel + " ---");
        prepareLevelWave(currentLevel);
        createWave(); 
        currentLevel++; 
    }

    public void checkAndProgress() {
        if (waveManager.isWaveEmpty() || waveManager.checkTreasureReached()) {
        
            WaveResult result = waveManager.generateResult();
            int waveScore = scoreService.computeScore(result);
            WaveSummary summary = new WaveSummary(result, waveScore);
            scoreHistory.addSummary(summary);
            
            //Affichage
            System.out.println("---*** RÉSULTAT DE LA VAGUE ***---");
            System.out.println("Héros engagés : " + result.heroesEngaged());
            System.out.println("Héros tués : " + result.heroesKilled());
            System.out.println("Trésor atteint : " + (result.treasureReached() ? "OUI" : "NON"));
            System.out.println("Score de la vague : " + summary.score());
            System.out.println("Score TOTAL : " + scoreHistory.getTotalScore());

            waveManager.reset(); 
            
            //niveau suivant
            startNewWave();
        }
    }

    public void playNextTurn() {
        waveManager.nextTurn();
    }

    public String consumeLastEvent() {
        return waveManager.consumeLastEvent();
    }

    public void reset() {
        currentWave.clear();
        waveManager.reset();
        currentLevel = 1;
    }

    public WaveManager getWaveManager() { return waveManager; }
    public CombatManager getCombatManager() { return combatManager; }
    public int getCurrentLevel() { return currentLevel - 1; }
    public ScoreHistory getScoreHistory() {return 
        this.scoreHistory;
        }
}
