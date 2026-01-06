package fr.communautedelanneau.dungeon.core.ai;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;

public interface MoveStrategy {
    Position nextMove(Dungeon dungeon, Position from, Position target);
}