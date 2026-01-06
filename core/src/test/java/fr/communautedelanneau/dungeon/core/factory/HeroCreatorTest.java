package fr.communautedelanneau.dungeon.core.factory;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.factory.hero.AragornCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.GandalfCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.GimliCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.HeroCreator;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gandalf;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

class HeroCreatorTest {

    @Test
    void aragornCreator_createsAragorn() {
        HeroCreator creator = new AragornCreator();

        Hero hero = creator.createHero();

        assertNotNull(hero, "Le héros créé ne doit pas être null");
        assertInstanceOf(Aragorn.class, hero, "Le héros doit être une instance d'Aragorn");
        assertFalse(hero.isDead(), "Un héros nouvellement créé ne doit pas être mort");
        assertTrue(hero.getHp() > 0, "Un héros nouvellement créé doit avoir des HP positifs");
    }

    @Test
    void gandalfCreator_createsGandalf() {
        HeroCreator creator = new GandalfCreator();

        Hero hero = creator.createHero();

        assertNotNull(hero);
        assertInstanceOf(Gandalf.class, hero);
        assertFalse(hero.isDead());
        assertTrue(hero.getHp() > 0);
    }

    @Test
    void gimliCreator_createsGimli() {
        HeroCreator creator = new GimliCreator();

        Hero hero = creator.createHero();

        assertNotNull(hero);
        assertInstanceOf(Gimli.class, hero);
        assertFalse(hero.isDead());
        assertTrue(hero.getHp() > 0);
    }

    @Test
    void creator_returnsNewInstance_eachTime() {
        HeroCreator creator = new AragornCreator();

        Hero hero1 = creator.createHero();
        Hero hero2 = creator.createHero();

        assertNotSame(hero1, hero2, "Chaque appel doit créer une nouvelle instance");
    }
}
