package fr.communautedelanneau.dungeon.core.edit;

import java.util.ArrayList;
import java.util.List;

import fr.communautedelanneau.dungeon.core.ai.BfsStrategy;
import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gandalf;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.manager.CombatManager;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;
import fr.communautedelanneau.dungeon.core.model.manager.WaveManager;
import fr.communautedelanneau.dungeon.core.model.manager.WaveResult;
import fr.communautedelanneau.dungeon.core.score.ScoreService;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;

public class WaveEditorService {
    private final Dungeon dungeon;
    private final WaveManager waveManager;
    private final CombatManager combatManager;
    private final MoveManager moveManager;
    private final HeroAiService aiService;

    private final List<Hero> currentWave = new ArrayList<>();
    private final ScoreService scoreService = new ScoreService();


    public WaveEditorService(Dungeon dungeon) {
        this.dungeon = dungeon;
        this.combatManager = new CombatManager(dungeon);
        this.moveManager = new MoveManager(dungeon);
        this.aiService = new HeroAiService(dungeon, moveManager, new BfsStrategy());
        this.waveManager = new WaveManager(dungeon, aiService, combatManager);
    }
    /*
    on ajoute un héros au brouillon de la vague
     */

    public void addHero(String type) {
        String t = type.toLowerCase();
        if (t.equals("aragorn")) {
            currentWave.add(new Aragorn());
            System.out.println("Aragorn a été ajouté ! ");
        } 
        else if (t.equals("gimli")) {
            currentWave.add(new Gimli()); 
            System.out.println("Gimli a été ajouté ! ");
        } 
        else if (t.equals("gandalf")) {
            currentWave.add(new Gandalf());
            System.out.println("Gandalf a été ajouté ! ");
        } 
        else {
            System.out.println("ERREUR : Type de héros inconnu : " + type);
        }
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

    public void playNextTurn() {
        waveManager.nextTurn();
    }

    public WaveManager getWaveManager() { return waveManager; }
    public CombatManager getCombatManager() { return combatManager; }
    public WaveSummary getWaveSummary() {
    WaveResult r = waveManager.getWaveResult();
    int score = scoreService.computeScore(r);
    return new WaveSummary(r, score);
}

}