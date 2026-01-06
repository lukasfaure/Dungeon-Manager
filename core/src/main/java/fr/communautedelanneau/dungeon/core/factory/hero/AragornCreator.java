package fr.communautedelanneau.dungeon.core.factory.hero;


import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

public class AragornCreator implements HeroCreator {

    @Override
    public Hero createHero() {
        return new Aragorn();
    }
}
