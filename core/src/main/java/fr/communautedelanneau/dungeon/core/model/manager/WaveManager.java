package fr.communautedelanneau.dungeon.core.model.manager;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.PositionFinder;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.events.GameEvent;
import fr.communautedelanneau.dungeon.core.model.events.TreasureReachedEvent;
import fr.communautedelanneau.dungeon.core.model.events.HeroDiedEvent;
import fr.communautedelanneau.dungeon.core.score.*;

public class WaveManager {
    private final List<Hero> activeHeroes = new ArrayList<>();
    private final Queue<Hero> waitingQueue = new LinkedList<>(); //les heros ne peuvent pas être sur la même case (donc file d'attente)
    private GameEvent lastEvent;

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
    public void startWave() {
    heroesEngaged = 0;
    heroesKilled = 0;
    explorationPoints = 0;
    treasureReached = false;

    activeHeroes.clear();
    waitingQueue.clear();
}

    public boolean isWaveFinished() {
    return treasureReached || (waitingQueue.isEmpty() && activeHeroes.isEmpty());
}





    public int getWaitingQueueSize() {
        return waitingQueue.size();
    }

    public GameEvent consumeLastEvent() {
        GameEvent event = lastEvent;
        lastEvent = null;
        return event;
    }

    private void trySpawnNextHero() { //on essaie de faire spawn les heros
        if (waitingQueue.isEmpty()) return;
        Position entryPos = dungeon.entry();
        // On fait spawn le hero si la case d'entrée est vide  (parce que un seul hero par case)
        if (dungeon.grid().cellAt(entryPos).getOccupant() == null) {
            Hero nextHero = waitingQueue.poll(); //on recupere l'hero à la tete de file
            dungeon.grid().cellAt(entryPos).setOccupant(nextHero);
            activeHeroes.add(nextHero);
            explorationPoints++; // le héros "entre" sur la case d'entrée

        }
    }

    private boolean isMonsterOnHeroCell(Hero hero) { //verification de la presence du monstre
        Position heroPos = PositionFinder.findHeroPosition(dungeon, hero);
        if (heroPos == null) return false;
        return dungeon.grid().cellAt(heroPos).getMonsters() != null;
    }

    private Position findHeroPosition(Hero h) { //position du hero
        return PositionFinder.findHeroPosition(dungeon, h);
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

    public WaveResult currentResultSnapshot() {
        return new WaveResult(heroesEngaged, heroesKilled, treasureReached(), explorationPoints);
    }

    /*
    on fait spawn les heros un par un, si un hero atteint une case où il y a un monstre -> il attack 
    sinon il avance en fonction de sa stratégie
    */
    public void nextTurn() {
        purgeDeadHeroes();
        for (Hero hero : new ArrayList<>(activeHeroes)) {
            if (isMonsterOnHeroCell(hero)) {
                combatManager.handleHeroAttack(hero);
            } else {
                aiService.step(hero);
                explorationPoints++;
            }
            if (hero.isDead()) {
                removeDeadHero(hero);
                continue;
            }
            //condition de victoire
            if (checkTreasureReached()) {
                if (!activeHeroes.isEmpty()) {
                    lastEvent = new TreasureReachedEvent(activeHeroes.get(0));
                }
                tresor=true;
                waitingQueue.clear(); 
                activeHeroes.clear(); 
                return; 
            }

            Position after = findHeroPosition(hero);

            // +1 si le héros a effectivement changé de case
            if (before != null && after != null && !after.equals(before)) {
                explorationPoints++;
            }

            // trésor atteint ?
            if (after != null && after.equals(dungeon.treasure())) {
                treasureReached = true;
            }
            if (treasureReached) {
            // on arrête la vague immédiatement
                break;
            }

        }
        trySpawnNextHero();
        combatManager.handleMonstersTurn();
        purgeDeadHeroes();
    }

    private void purgeDeadHeroes() {
        for (Hero hero : new ArrayList<>(activeHeroes)) {
            if (hero.isDead()) {
                removeDeadHero(hero);
            }
        }
    }

    private void removeDeadHero(Hero hero) {
        Position deadPos = findHeroPosition(hero);
        if (deadPos != null) {
            dungeon.grid().cellAt(deadPos).setOccupant(null);
        }
        activeHeroes.remove(hero);
        heroesKilled++;
        lastEvent = new HeroDiedEvent(hero);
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
