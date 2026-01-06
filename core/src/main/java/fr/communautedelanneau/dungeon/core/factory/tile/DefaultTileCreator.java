package fr.communautedelanneau.dungeon.core.factory.tile;

import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

public class DefaultTileCreator implements TileCreator {

    @Override
    public Tile createFloor(int cost) {
        return new FloorTile(cost);
    }

    @Override
    public Tile createWall(int cost) {
        return new WallTile(cost);
    }

    @Override
    public Tile createTrap(int damage, int cost) {
        return new TrapTile(damage, cost);
    }

    @Override
    public Tile createEntry(int cost) {
        return new EntryTile(cost);
    }

    @Override
    public Tile createTreasure(int cost) {
        return new TreasureTile(cost);
    }
}
