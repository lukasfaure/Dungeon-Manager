package fr.communautedelanneau.dungeon.core.factory;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.factory.monster.DefaultMonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;
import fr.communautedelanneau.dungeon.core.model.monster.Goblin;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.monster.Nazgul;
import fr.communautedelanneau.dungeon.core.model.monster.Urukhai;

class MonsterCreatorTest {

    @Test
    void createGoblin_createsGoblin() {
        MonsterCreator creator = new DefaultMonsterCreator();

        Monster monster = creator.createGoblin();

        assertNotNull(monster);
        assertInstanceOf(Goblin.class, monster);
    }

    @Test
    void createUrukhai_createsUrukhai() {
        MonsterCreator creator = new DefaultMonsterCreator();

        Monster monster = creator.createUrukhai();

        assertNotNull(monster);
        assertInstanceOf(Urukhai.class, monster);
    }

    @Test
    void createNazgul_createsNazgul() {
        MonsterCreator creator = new DefaultMonsterCreator();

        Monster monster = creator.createNazgul();

        assertNotNull(monster);
        assertInstanceOf(Nazgul.class, monster);
    }

    @Test
    void creator_returnsNewInstance_eachTime() {
        MonsterCreator creator = new DefaultMonsterCreator();

        Monster m1 = creator.createGoblin();
        Monster m2 = creator.createGoblin();

        assertNotSame(m1, m2);
    }
}
