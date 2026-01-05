package main.java.fr.communautedelanneau.dungeon.core.model.visitor;

import fr.communautedelanneau.dungeon.core.model.hero.Hero;

public class DamageVisitor implements TileVisitor {

    private final int damage;

    public DamageVisitor(int damage) {
        
        this.damage = damage;
    }

    @Override
    public void visitHero(Hero h) {
        h.applyDamage(damage);
    }

    
}