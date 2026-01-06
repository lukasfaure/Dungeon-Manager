package fr.communautedelanneau.dungeon.core.factory;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.hero.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroCreatorTest {

    @Test
    void aragornCreator_createsAragorn_withStartCell() {
        HeroCreator creator = new AragornCreator();
        Cell start = new Cell();

        Hero hero = creator.createHero(start);

        assertNotNull(hero);
        assertInstanceOf(Aragorn.class, hero);
        assertSame(start, hero.getCell());
    }

    @Test
    void gandalfCreator_createsGandalf_withStartCell() {
        HeroCreator creator = new GandalfCreator();
        Cell start = new Cell();

        Hero hero = creator.createHero(start);

        assertNotNull(hero);
        assertInstanceOf(Gandalf.class, hero);
        assertSame(start, hero.getCell());
    }

    @Test
    void gimliCreator_createsGimli_withStartCell() {
        HeroCreator creator = new GimliCreator();
        Cell start = new Cell();

        Hero hero = creator.createHero(start);

        assertNotNull(hero);
        assertInstanceOf(Gimli.class, hero);
        assertSame(start, hero.getCell());
    }

    @Test
    void creators_returnDifferentInstances_eachTime() {
        HeroCreator creator = new AragornCreator();
        Cell start = new Cell();

        Hero h1 = creator.createHero(start);
        Hero h2 = creator.createHero(start);

        assertNotSame(h1, h2);
    }
}
