package main.java.fr.communautedelanneau.dungeon.core.model.visitor;

import fr.communautedelanneau.dungeon.core.model.hero.Hero;


public interface TileVisitor {
    void visitHero(Hero h);
    
    
}
