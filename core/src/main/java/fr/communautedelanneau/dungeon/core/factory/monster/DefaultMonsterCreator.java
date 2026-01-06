package fr.communautedelanneau.dungeon.core.factory.monster;

import fr.communautedelanneau.dungeon.core.model.monster.Goblin;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.monster.Nazgul;
import fr.communautedelanneau.dungeon.core.model.monster.Urukhai;

public class DefaultMonsterCreator implements MonsterCreator {

    @Override
    public Monster createGoblin() {
        return new Goblin();
    }

    @Override
    public Monster createUrukhai() {
        return new Urukhai();
    }

    @Override
    public Monster createNazgul() {
        return new Nazgul();
    }
}
