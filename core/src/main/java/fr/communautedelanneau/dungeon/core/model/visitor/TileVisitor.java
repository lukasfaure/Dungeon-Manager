package fr.communautedelanneau.dungeon.core.model.visitor;

import fr.communautedelanneau.dungeon.core.model.tile.Tile;


public interface TileVisitor {
    void visitTile(Tile t);
    
    
}
