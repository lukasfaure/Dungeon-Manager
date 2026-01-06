package fr.communautedelanneau.dungeon.core.factory;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.hero.Gandalf;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

public class GandalfCreator implements HeroCreator {

    @Override
    public Hero createHero(Cell startCell) {
        return new Gandalf(startCell);
    }
}
