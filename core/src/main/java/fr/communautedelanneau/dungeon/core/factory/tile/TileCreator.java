
package fr.communautedelanneau.dungeon.core.factory.tile;

import fr.communautedelanneau.dungeon.core.model.tile.Tile;

public interface  TileCreator {

    Tile createFloor();
    Tile createWall();
    Tile createTrap();
    Tile createEntry();
    Tile createTreasure();
}
    
    
