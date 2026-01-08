package fr.communautedelanneau.dungeon.core.model;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.monster.Goblin;
import fr.communautedelanneau.dungeon.core.model.monster.Nazgul;
import fr.communautedelanneau.dungeon.core.model.monster.Urukhai;

class MonsterTest{
    @Test
    void testGoblinStats() {
        Goblin goblin = new Goblin();
        
        assertEquals(45, goblin.getHp(), "Le Gobelin devrait avoir 45 HP");
        assertEquals(15, goblin.getCost(), "Le Gobelin devrait coûter 15");
        assertEquals(1, goblin.getPortee(), "Le Gobelin devrait avoir une portée de 1");
        assertEquals(12, goblin.attack(), "L'attaque du Gobelin devrait être de 12");
    }

    @Test
    void testUrukhaiDamageReduction() {
        Urukhai uruk = new Urukhai();
        // L'Uruk-Hai a 80 HP et réduit les dégâts de 2.
        // On lui inflige 10 -> il devrait recevoir 10 - 2 = 8.
        uruk.applyDamage(10);
        assertEquals(113, uruk.getHp(), "L'Uruk-Hai devrait avoir 113 HP (120 - 7)");
    }

    @Test
    void testMonsterDeath() {
        Nazgul nazgul = new Nazgul();
        assertFalse(nazgul.isDead(), "Le Nazgûl ne devrait pas être mort au début");
        // On lui inflige plus que ses 140 HP
        nazgul.applyDamage(200);
        assertTrue(nazgul.isDead(), "Le Nazgûl devrait être mort après 200 dégâts");
        assertEquals(0, nazgul.getHp(), "Les HP ne devraient pas être négatifs");
    }

    @Test
    void testNazgulRange() {
        Nazgul nazgul = new Nazgul();
        assertEquals(2, nazgul.getPortee(), "Le Nazgûl doit pouvoir attaquer à distance (portée 2)");
    }
}
