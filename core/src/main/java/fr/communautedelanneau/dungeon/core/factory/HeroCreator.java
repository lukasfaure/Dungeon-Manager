package fr.communautedelanneau.dungeon.core.factory;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

public interface HeroCreator {
    Hero createHero(Cell startCell);
}
