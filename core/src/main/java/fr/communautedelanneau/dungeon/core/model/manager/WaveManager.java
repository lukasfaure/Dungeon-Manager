package fr.communautedelanneau.dungeon.core.model.manager;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

public class WaveManager {
    private final List<Hero> activeHeroes = new ArrayList<>();
    private final Queue<Hero> waitingQueue = new LinkedList<>(); //les heros ne peuvent pas être sur la même case (donc file d'attente)
    private String lastEvent;
    
    private final HeroAiService aiService;
    private final CombatManager combatManager;
    private final Dungeon dungeon;

    public WaveManager(Dungeon dungeon, HeroAiService aiService, CombatManager combatManager) {
        this.dungeon = dungeon;
        this.aiService = aiService;
        this.combatManager = combatManager;
    }

    public void addHeroesToWave(List<Hero> heroes) { //creation de file d'attente (vague)
        waitingQueue.addAll(heroes);
    }

    public int getWaitingQueueSize() {
        return waitingQueue.size();
    }

    public String consumeLastEvent() {
        String msg = lastEvent;
        lastEvent = null;
        return msg;
    }

    public void reset() {
        activeHeroes.clear();
        waitingQueue.clear();
        lastEvent = null;
    }

    private void trySpawnNextHero() {
        if (waitingQueue.isEmpty()) return;
        Position entryPos = dungeon.entry();
        // On fait spawn le hero si la case d'entrée est vide  (parce que un seul hero par case)
        if (dungeon.grid().cellAt(entryPos).getOccupant() == null) {
            Hero nextHero = waitingQueue.poll(); //on recupere l'hero à la tete de file
            dungeon.grid().cellAt(entryPos).setOccupant(nextHero);
            activeHeroes.add(nextHero);
        }
    }

    private boolean isMonsterOnHeroCell(Hero hero) {
        Grid g = dungeon.grid();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < g.width(); x++) {
                Position p = new Position(x, y);
                if (g.cellAt(p).getOccupant() == hero) {
                    return g.cellAt(p).getMonsters() != null;
                }
            }
        }
        return false;
    }

    private Position findHeroPosition(Hero h) {
        Grid g = dungeon.grid();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < g.width(); x++) {
                Position p = new Position(x, y);
                if (g.cellAt(p).getOccupant() == h) return p;
            }
        }
        return null;
    }

    public boolean isWaveEmpty() {
        return activeHeroes.isEmpty() && waitingQueue.isEmpty();
    }

    /*
    on fait spawn les heros un par un, si un hero atteint une case où il y a un monstre -> il attack 
    sinon il avance en fonction de sa stratégie
    */
    public void nextTurn() {
        for (Hero hero : new ArrayList<>(activeHeroes)) {
            if (hero.isDead()) {
                Position deadPos = findHeroPosition(hero); 
                if (deadPos != null) {
                    dungeon.grid().cellAt(deadPos).setOccupant(null); 
                }
                activeHeroes.remove(hero);
                continue;
            }
            if (isMonsterOnHeroCell(hero)) {
                combatManager.handleHeroAttack(hero);
            } else {
                aiService.step(hero);
            }
            //condition de victoire
            Position pos = findHeroPosition(hero);
            if (pos != null && pos.equals(dungeon.treasure())) {
                lastEvent = "VICTOIRE ! Le trésor a été atteint";
                System.out.println(lastEvent);
                clearAllHeroes();
                return; 
            }
        }
        trySpawnNextHero();
        combatManager.handleMonstersTurn();
    }

    private void clearAllHeroes() {
        Grid g = dungeon.grid();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < g.width(); x++) {
                Position p = new Position(x, y);
                if (g.cellAt(p).getOccupant() != null) {
                    g.cellAt(p).setOccupant(null);
                }
            }
        }
        activeHeroes.clear();
        waitingQueue.clear();
    }
}
