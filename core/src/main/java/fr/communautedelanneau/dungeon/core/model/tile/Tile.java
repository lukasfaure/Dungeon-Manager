package fr.communautedelanneau.dungeon.core.model.tile;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;

public interface Tile {
    String type();
    boolean isWalkable();
    int cost();
    void accept(TileVisitor visitor, Cell cell);
    
}