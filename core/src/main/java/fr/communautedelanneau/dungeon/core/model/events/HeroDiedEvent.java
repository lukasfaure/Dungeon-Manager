package fr.communautedelanneau.dungeon.core.model.events;

import fr.communautedelanneau.dungeon.core.model.hero.Hero;

/**
 * Événement déclenché quand un héros meurt.
 */
public final class HeroDiedEvent extends GameEvent {
    private final Hero hero;

    public HeroDiedEvent(Hero hero) {
        this.hero = hero;
    }

    public Hero getHero() {
        return hero;
    }
}
