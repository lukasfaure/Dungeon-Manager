package fr.communautedelanneau.dungeon.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.monster.*;

class MonsterTest{
    @Test
    void testGoblinStats() {
        Goblin goblin = new Goblin();
        
        assertEquals(30, goblin.getHp(), "Le Gobelin devrait avoir 30 HP");
        assertEquals(5, goblin.getCost(), "Le Gobelin devrait coûter 5");
        assertEquals(1, goblin.getPortee(), "Le Gobelin devrait avoir une portée de 1");
        assertEquals(10, goblin.attack(), "L'attaque du Gobelin devrait être de 10");
    }

    @Test
    void testUrukhaiDamageReduction() {
        UrukHai uruk = new Urukhai();
        // L'Uruk-Hai a 80 HP et réduit les dégâts de 2.
        // On lui inflige 10 -> il devrait recevoir 10 - 2 = 8.
        uruk.applyDamage(10);
        assertEquals(72, uruk.getHp(), "L'Uruk-Hai devrait avoir 72 HP (80 - 8)");
    }

    @Test
    void testMonsterDeath() {
        Nazgul nazgul = new Nazgul();
        assertFalse(nazgul.isDead(), "Le Nazgûl ne devrait pas être mort au début");
        // On lui inflige plus que ses 150 HP
        nazgul.applyDamage(200);
        assertTrue(nazgul.isDead(), "Le Nazgûl devrait être mort après 200 dégâts");
        assertEquals(0, nazgul.getHp(), "Les HP ne devraient pas être négatifs");
    }

    @Test
    void testNazgulRange() {
        Nazgul nazgul = new Nazgul();
        assertEquals(3, nazgul.getPortee(), "Le Nazgûl doit pouvoir attaquer à distance (portée 3)");
    }
}