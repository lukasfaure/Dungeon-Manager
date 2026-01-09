package fr.communautedelanneau.dungeon.core.model.events;

import fr.communautedelanneau.dungeon.core.model.hero.Hero;

/**
 * Événement déclenché quand un héros atteint le trésor.
 */
public final class TreasureReachedEvent extends GameEvent {
    private final Hero hero;

    public TreasureReachedEvent(Hero hero) {
        this.hero = hero;
    }

    public Hero getHero() {
        return hero;
    }
}
