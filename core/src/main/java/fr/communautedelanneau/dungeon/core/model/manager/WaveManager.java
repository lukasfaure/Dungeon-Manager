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
        // Stats de la vague (MVP score)
    // Stats de la vague (MVP score)
    private int heroesEngaged = 0;
    private int heroesKilled = 0;
    private int explorationPoints = 0;
    private boolean treasureReached = false;


    private final HeroAiService aiService;
    private final CombatManager combatManager;
    private final Dungeon dungeon;
    

    public WaveManager(Dungeon dungeon, HeroAiService aiService, CombatManager combatManager) {
        this.dungeon = dungeon;
        this.aiService = aiService;
        this.combatManager = combatManager;
    }

    public void addHeroesToWave(List<Hero> heroes) {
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

    private void trySpawnNextHero() {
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

    private boolean isMonsterOnHeroCell(Hero hero) {
        Grid g = dungeon.grid();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < g.width(); x++) {
                Position p = new Position(x, y);
                if (g.cellAt(p).getOccupant() == hero) {
                    return !g.cellAt(p).getMonsters().isEmpty();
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

    /*
    on fait spawn les heros un par un, si un hero atteint une case où il y a un monstre -> il attack 
    sinon il avance en fonction de sa stratégie
    */
    public void nextTurn() {
        for (Hero hero : new ArrayList<>(activeHeroes)) {
            if (hero.isDead()) {
                heroesKilled++;
                Position deadPos = findHeroPosition(hero); 
                if (deadPos != null) {
                    dungeon.grid().cellAt(deadPos).setOccupant(null); 
                }
                activeHeroes.remove(hero);
                continue;
            }
            Position before = findHeroPosition(hero);

            if (isMonsterOnHeroCell(hero)) {
                combatManager.handleHeroAttack(hero);
            } else {
                aiService.step(hero);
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
        if (!treasureReached) {
            trySpawnNextHero();
            combatManager.handleMonstersTurn();
}

    }
    public WaveResult getWaveResult() {
    return new WaveResult(
            heroesEngaged,
            heroesKilled,
            treasureReached,
            explorationPoints
    );
}

}

