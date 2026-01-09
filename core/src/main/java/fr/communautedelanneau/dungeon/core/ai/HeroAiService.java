package fr.communautedelanneau.dungeon.core.ai;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.PositionFinder;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;

public final class HeroAiService {

    private final Dungeon dungeon;
    private final MoveManager moveManager;
    private final MoveStrategy strategy;

    public HeroAiService(Dungeon dungeon, MoveManager moveManager, MoveStrategy strategy) {
        this.dungeon = dungeon;
        this.moveManager = moveManager;
        this.strategy = strategy;
    }

    public boolean step(Hero hero) {
        Position from = PositionFinder.findHeroPosition(dungeon, hero);
        if (from == null) return false;

        Position target = dungeon.treasure();
        Position next = strategy.nextMove(dungeon, from, target);
        if (next.equals(from)) return false;

        int dx = next.x() - from.x();
        int dy = next.y() - from.y();

        return moveManager.moveHero(hero, dx, dy);
    }

}