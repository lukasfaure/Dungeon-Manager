package fr.communautedelanneau.dungeon.core.factory;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

public class GimliCreator implements HeroCreator {

    @Override
    public Hero createHero(Cell startCell) {
        return new Gimli(startCell);
    }
}
