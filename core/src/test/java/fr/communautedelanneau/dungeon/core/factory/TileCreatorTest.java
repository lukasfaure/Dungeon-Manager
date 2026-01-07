package fr.communautedelanneau.dungeon.core.factory;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;


class TileCreatorTest {

    @Test
    void createFloor_createsFloorTile() {
        TileCreator creator = new DefaultTileCreator();

        Tile tile = creator.createFloor();

        assertNotNull(tile);
        assertInstanceOf(FloorTile.class, tile);
    }

    @Test
    void createWall_createsWallTile() {
        TileCreator creator = new DefaultTileCreator();

        Tile tile = creator.createWall();

        assertNotNull(tile);
        assertInstanceOf(WallTile.class, tile);
    }

    @Test
    void createTrap_createsTrapTile() {
        TileCreator creator = new DefaultTileCreator();

        Tile tile = creator.createTrap();

        assertNotNull(tile);
        assertInstanceOf(TrapTile.class, tile);
    }

    @Test
    void createEntry_createsEntryTile() {
        TileCreator creator = new DefaultTileCreator();

        Tile tile = creator.createEntry();

        assertNotNull(tile);
        assertInstanceOf(EntryTile.class, tile);
    }

    @Test
    void createTreasure_createsTreasureTile() {
        TileCreator creator = new DefaultTileCreator();

        Tile tile = creator.createTreasure();

        assertNotNull(tile);
        assertInstanceOf(TreasureTile.class, tile);
    }

    @Test
    void creator_returnsNewInstance_eachTime() {
        TileCreator creator = new DefaultTileCreator();

        Tile t1 = creator.createWall();
        Tile t2 = creator.createWall();

        assertNotSame(t1, t2, "Chaque appel doit créer une nouvelle instance de tuile");
    }
}
