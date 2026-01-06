package fr.communautedelanneau.dungeon.core.factory;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

public class AragornCreator implements HeroCreator {

    @Override
    public Hero createHero(Cell startCell) {
        return new Aragorn(startCell);
    }
}
