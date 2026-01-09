package fr.communautedelanneau.dungeon.core.factory.monster;

import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.monster.MonsterType;

public interface MonsterCreator {

    Monster createGoblin();

    Monster createUrukhai();

    Monster createNazgul();

    default Monster create(MonsterType type) {
        if (type == null) {
            throw new IllegalArgumentException("Monster type cannot be null.");
        }
        return switch (type) {
            case GOBLIN -> createGoblin();
            case NAZGUL -> createNazgul();
            case URUKHAI -> createUrukhai();
        };
    }
}
