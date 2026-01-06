package fr.communautedelanneau.dungeon.core.factory.hero;


import fr.communautedelanneau.dungeon.core.model.hero.Gandalf;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

public class GandalfCreator implements HeroCreator {

    @Override
    public Hero createHero() {
        return new Gandalf();
    }
}
