package fr.communautedelanneau.dungeon.core.factory.monster;

import fr.communautedelanneau.dungeon.core.model.monster.Monster;

public interface MonsterCreator {

    Monster createGoblin();

    Monster createUrukhai();

    Monster createNazgul();
}
