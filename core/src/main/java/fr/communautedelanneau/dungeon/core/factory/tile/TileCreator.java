
package fr.communautedelanneau.dungeon.core.factory.tile;

import fr.communautedelanneau.dungeon.core.model.tile.Tile;

public interface  TileCreator {

    Tile createFloor(int cost);
    Tile createWall(int cost);
    Tile createTrap(int damage, int cost);
    Tile createEntry(int cost);
    Tile createTreasure(int cost);
}
    
    
