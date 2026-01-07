package fr.communautedelanneau.dungeon.core.factory.tile;

import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

public class DefaultTileCreator implements TileCreator {

    @Override
    public Tile createFloor() {
        return new FloorTile();
    }

    @Override
    public Tile createWall() {
        return new WallTile();
    }

    @Override
    public Tile createTrap() {
        return new TrapTile();
    }

    @Override
    public Tile createEntry() {
        return new EntryTile();
    }

    @Override
    public Tile createTreasure() {
        return new TreasureTile();
    }
}
