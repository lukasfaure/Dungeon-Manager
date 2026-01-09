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
import fr.communautedelanneau.dungeon.core.score.*;
import fr.communautedelanneau.dungeon.core.utils.Ansi;

public class WaveManager {
    private final List<Hero> activeHeroes = new ArrayList<>();
    private final Queue<Hero> waitingQueue = new LinkedList<>(); //les heros ne peuvent pas être sur la même case (donc file d'attente)
    private String lastEvent;

    private int heroesKilled = 0;
    private int heroesEngaged = 0;
    private int explorationPoints = 0;
    private boolean tresor = false;
    
    private final HeroAiService aiService;
    private final CombatManager combatManager;
    private final Dungeon dungeon;

    public WaveManager(Dungeon dungeon, HeroAiService aiService, CombatManager combatManager) {
        this.dungeon = dungeon;
        this.aiService = aiService;
        this.combatManager = combatManager;
    }

    public void addHeroesToWave(List<Hero> heroes) { //creation de file d'attente (vague)
        heroesEngaged += heroes.size();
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

    private void trySpawnNextHero() { //on essaie de faire spawn les heros
        if (waitingQueue.isEmpty()) return;
        Position entryPos = dungeon.entry();
        // On fait spawn le hero si la case d'entrée est vide  (parce que un seul hero par case)
        if (dungeon.grid().cellAt(entryPos).getOccupant() == null) {
            Hero nextHero = waitingQueue.poll(); //on recupere l'hero à la tete de file
            dungeon.grid().cellAt(entryPos).setOccupant(nextHero);
            activeHeroes.add(nextHero);
        }
    }

    private boolean isMonsterOnHeroCell(Hero hero) { //verification de la presence du monstre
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

    private Position findHeroPosition(Hero h) { //position du hero
        Grid g = dungeon.grid();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < g.width(); x++) {
                Position p = new Position(x, y);
                if (g.cellAt(p).getOccupant() == h) return p;
            }
        }
        return null;
    }

    public boolean checkTreasureReached() { //le tresor atteint ?
        for (Hero hero : activeHeroes) {
            Position pos = findHeroPosition(hero);
            if (pos != null && pos.equals(dungeon.treasure())) {
                return true;
            }
        }
        return false;
    }

    public boolean isWaveEmpty() {
        return activeHeroes.isEmpty() && waitingQueue.isEmpty();
    }

    public WaveResult generateResult() { //pour generer le resultat
        return new WaveResult(heroesEngaged, heroesKilled, tresor, explorationPoints);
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
                heroesKilled++;
                continue;
            }
            if (isMonsterOnHeroCell(hero)) {
                combatManager.handleHeroAttack(hero);
            } else {
                aiService.step(hero);
                explorationPoints++;
            }
            //condition de victoire
            if (checkTreasureReached()) {
                lastEvent = Ansi.RED+"DEFAITE ! Le trésor a été pillé !!!"+Ansi.RESET;
                tresor=true;
                System.out.println(lastEvent);
                waitingQueue.clear(); 
                activeHeroes.clear(); 
                return; 
            }
        }
        trySpawnNextHero();
        combatManager.handleMonstersTurn();
    }


    public void reset() { //on reset tous
        Grid g = dungeon.grid();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < g.width(); x++) {
                g.cellAt(new Position(x, y)).setOccupant(null);
            }
        }
        activeHeroes.clear();
        waitingQueue.clear();
        lastEvent = null;
        heroesKilled = 0;
        heroesEngaged = 0;
        explorationPoints = 0;
        tresor=false;

    }

    public boolean treasureReached() {
        return tresor;
    }
}
