package fr.communautedelanneau.dungeon.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;


class HeroTest{
    @Test
    void testGimliSpecialCapacity() {
        Gimli gimli = new Gimli(); // Initialisé à 170 PV
        
        // Dégâts reçus : 100 -> infligés réellement : 100 * 0.65 = 65
        gimli.applyDamage(100);
        
        assertEquals(105, gimli.getHp(), "Gimli devrait avoir 105 PV (170 - 65)");
        assertEquals(30, gimli.attack(), "L'attaque de Gimli doit être de 30");
    }

    @Test
    void testAragornStats() {
        Aragorn aragorn = new Aragorn(); // Initialisé à 120 PV
        
        aragorn.applyDamage(40);
        
        assertEquals(80, aragorn.getHp(), "Aragorn devrait avoir 80 PV (120 - 40)");
        assertEquals(40, aragorn.attack(), "L'attaque d'Aragorn doit être de 40");
    }

    @Test
    void testHeroDeath() {
        Aragorn aragorn = new Aragorn();
        aragorn.applyDamage(200); // Dégâts supérieurs aux PV
        
        assertTrue(aragorn.isDead(), "Le héros doit être considéré mort");
        assertEquals(0, aragorn.getHp(), "Les PV ne doivent pas être négatifs (Math.max(0, ...))");
    }
}
