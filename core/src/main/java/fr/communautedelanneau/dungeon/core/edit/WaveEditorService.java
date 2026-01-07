package fr.communautedelanneau.dungeon.core.edit;

import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.ai.BfsStrategy;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.manager.*;
import fr.communautedelanneau.dungeon.core.model.hero.*;

import java.util.ArrayList;
import java.util.List;

public class WaveEditorService {
    private final Dungeon dungeon;
    private final WaveManager waveManager;
    private final CombatManager combatManager;
    private final MoveManager moveManager;
    private final HeroAiService aiService;

    private final List<Hero> currentWave = new ArrayList<>();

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
}