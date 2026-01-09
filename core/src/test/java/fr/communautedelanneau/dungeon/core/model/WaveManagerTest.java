package fr.communautedelanneau.dungeon.core.model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.ai.BfsStrategy;
import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.manager.CombatManager;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;
import fr.communautedelanneau.dungeon.core.model.manager.WaveManager;
import fr.communautedelanneau.dungeon.core.model.monster.Goblin;

class WaveManagerTest {
    private Dungeon dungeon;
    private WaveManager waveManager;
    private CombatManager combatManager;
    private MoveManager moveManager;

    @BeforeEach
    void setUp() {
        // Donjon 5x5 avec entrée en (0,0) et trésor en (4,4)
        dungeon = Dungeon.create(5, 5, new Position(0, 0), new Position(4, 4));
        combatManager = new CombatManager(dungeon);
        moveManager = new MoveManager(dungeon);
        
        // Utilisation de la stratégie BFS pour les tests
        HeroAiService aiService = new HeroAiService(dungeon, moveManager, new BfsStrategy());
        waveManager = new WaveManager(dungeon, aiService, combatManager);
    }

    @Test
    void testSpawnQueueRespectsEntryOccupancy() {
        Aragorn a1 = new Aragorn();
        Aragorn a2 = new Aragorn();
        waveManager.addHeroesToWave(List.of(a1, a2));

        // Tour 1 : a1 spawn en (0,0)
        waveManager.nextTurn();
        
        // On bloque a1 manuellement pour qu'il ne puisse pas bouger au tour 2
        // on vérifie l'état après le spawn
        assertEquals(a1, dungeon.grid().cellAt(dungeon.entry()).getOccupant());

        // Tour 2 : a1 bouge et a2 spawn en (0,0)
        waveManager.nextTurn();

        Occupant occupant = dungeon.grid().cellAt(dungeon.entry()).getOccupant();
        assertEquals(a2, occupant, "Le second héros ne doit pas avoir spawn sur l'entrée occupée");
    }

    @Test
    void testHeroAttackPriority() {
        Aragorn aragorn = new Aragorn();
        Goblin goblin = new Goblin(); // 45 HP
        
        waveManager.addHeroesToWave(List.of(aragorn));
        
        // On force le spawn et on place un monstre sur la même case
        waveManager.nextTurn();
        Position entry = dungeon.entry();
        dungeon.grid().cellAt(entry).addMonster(goblin);

        // Tour suivant : Aragorn doit attaquer et non bouger
        waveManager.nextTurn();

        assertFalse(goblin.isDead(), "Le gobelin ne devrait pas être mort");
        assertEquals(5, goblin.getHp(), "Le gobelin devrait avoir 5 HP après l'attaque");
        assertEquals(aragorn, dungeon.grid().cellAt(entry).getOccupant(), "Aragorn ne devrait pas avoir bougé car il combattait");
    }

    @Test
    void testDeadHeroIsRemovedFromGrid() {
        Aragorn aragorn = new Aragorn();
        waveManager.addHeroesToWave(List.of(aragorn));
        // Spawn du héros
        waveManager.nextTurn();
        Position entry = dungeon.entry();
        // On simule sa mort (HP = 0)
        aragorn.setHp(0); 
        // Tour suivant : le WaveManager doit nettoyer la cellule
        waveManager.nextTurn();
        assertNull(dungeon.grid().cellAt(entry).getOccupant(), "Le héros mort doit être retiré de la cellule");
    }

    @Test
    void testSequentialSpawnAfterMovement() {
        Aragorn a1 = new Aragorn();
        Aragorn a2 = new Aragorn();
        waveManager.addHeroesToWave(List.of(a1, a2));

        // Tour 1 : Spawn de A1 en (0,0)
        waveManager.nextTurn();
        
        // On déplace A1 manuellement pour libérer l'entrée
        moveManager.moveHero(a1, 1, 0); 
        
        // Tour 2 : L'entrée est libre, A2 doit spawn et A1 va bouger de (1,0) en fonction de la stratégie bfs
        waveManager.nextTurn();

        assertEquals(a2, dungeon.grid().cellAt(new Position(0, 0)).getOccupant(), "Le second héros devrait avoir spawn");
        assertNotEquals(a1, dungeon.grid().cellAt(new Position(1, 0)).getOccupant(), "Le premier héros ne devrait pas être en (1,0)"); //a1 va bouger avec nextturn en suivant la strategy bfs
    }
}
