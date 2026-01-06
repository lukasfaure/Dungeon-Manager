package fr.communautedelanneau.dungeon.core.model;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;
import fr.communautedelanneau.dungeon.core.model.manager.CombatManager;
import fr.communautedelanneau.dungeon.core.model.monster.Goblin;
import fr.communautedelanneau.dungeon.core.model.monster.Nazgul;

class CombatManagerTest {
    private Dungeon dungeon;
    private CombatManager combatManager;
    private Aragorn aragorn;
    private Gimli gimli;

    @BeforeEach
    void setUp() {
        // donjon de test 10x10
        dungeon = Dungeon.create(10, 10, new Position(0, 0), new Position(9, 9));
        combatManager = new CombatManager(dungeon);
        aragorn = new Aragorn(); // 100 HP
        gimli = new Gimli();     // 200 HP
    }

    @Test
    void testNazgulAttackAtRange() {
        // Le Nazgul a une portée de 3
        Nazgul nazgul = new Nazgul();
        Position posNazgul = new Position(5, 5);
        // Aragorn est à une distance de 2 (donc à portée)
        Position posAragorn = new Position(7, 5);

        dungeon.grid().cellAt(posNazgul).addMonster(nazgul);
        dungeon.grid().cellAt(posAragorn).setOccupant(aragorn);

        combatManager.handleMonstersTurn();

        // Attaque Nazgul = 40. 100 - 40 = 60.
        assertEquals(60, aragorn.getHp(), "Aragorn devrait avoir 60 HP après l'attaque du Nazgul");
    }

    @Test
    void testGoblinAttackGimli() {
        // Le Goblin a une portée de 1
        Goblin goblin = new Goblin();
        Position posGoblin = new Position(1, 1);
        Position posGimli = new Position(1, 2); // À portée 1

        dungeon.grid().cellAt(posGoblin).addMonster(goblin);
        dungeon.grid().cellAt(posGimli).setOccupant(gimli);

        combatManager.handleMonstersTurn();

        // Attaque Goblin = 10. 
        // Gimli réduit de 50% -> 200 - (10 * 0.5) = 195
        assertEquals(195, gimli.getHp(), "Gimli devrait avoir réduit les dégâts du Goblin de moitié");
    }

    @Test
    void testHeroClearsCell() {
        Goblin goblin = new Goblin(); // 30 HP
        Position pos = new Position(0, 0);
        dungeon.grid().cellAt(pos).setOccupant(aragorn);
        dungeon.grid().cellAt(pos).addMonster(goblin);

        // Aragorn attaque à 150
        combatManager.handleHeroAttack(aragorn);

        assertTrue(goblin.isDead(), "Le goblin devrait être mort");
        assertTrue(dungeon.grid().cellAt(pos).getMonsters().isEmpty(), "La cellule devrait être nettoyée du monstre");
    }

    @Test
    void testHeroRemovalOnDeath() {
        Nazgul nazgul = new Nazgul(); // 40 ATK
        Position posN = new Position(0,0);
        Position posA = new Position(1,0);
        
        dungeon.grid().cellAt(posN).addMonster(nazgul);
        dungeon.grid().cellAt(posA).setOccupant(aragorn);
        
        // On force Aragorn à avoir peu de PV (par exemple 10)
        aragorn.setHp(10);
        
        combatManager.handleMonstersTurn();
        
        assertTrue(aragorn.isDead(), "Aragorn devrait être mort");
        assertNull(dungeon.grid().cellAt(posA).getOccupant(), "Le héros mort doit être retiré de la cellule");
    }
}