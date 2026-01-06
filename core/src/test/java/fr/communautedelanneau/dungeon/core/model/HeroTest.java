package fr.communautedelanneau.dungeon.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;

import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;


class HeroTest{
    private Cell mockCell;

    @BeforeEach
    void setUp() {
        mockCell = mock(Cell.class);
    }

    @Test
    void testGimliSpecialCapacity() {
        Gimli gimli = new Gimli(mockCell); // Initialisé à 200 PV
        
        // Dégâts reçus : 100 -> infligés réellement : 100 * 0.5 = 50
        gimli.applyDamage(100);
        
        assertEquals(150, gimli.getHp(), "Gimli devrait avoir 150 PV (200 - 50)");
        assertEquals(50, gimli.attack(), "L'attaque de Gimli doit être de 100");
    }

    @Test
    void testAragornStats() {
        Aragorn aragorn = new Aragorn(mockCell); // Initialisé à 100 PV
        
        aragorn.applyDamage(40);
        
        assertEquals(60, aragorn.getHp(), "Aragorn devrait avoir 60 PV (100 - 40)");
        assertEquals(150, aragorn.attack(), "L'attaque d'Aragorn doit être de 150");
    }

    @Test
    void testHeroDeath() {
        Aragorn aragorn = new Aragorn(mockCell);
        aragorn.applyDamage(200); // Dégâts supérieurs aux PV
        
        assertTrue(aragorn.isDead(), "Le héros doit être considéré mort");
        assertEquals(0, aragorn.getHp(), "Les PV ne doivent pas être négatifs (Math.max(0, ...))");
    }
}