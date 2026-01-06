package fr.communautedelanneau.dungeon.core.model;

import fr.communautedelanneau.dungeon.core.model.tiles.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tiles.TreasureTile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DungeonCreationTest {

    @Test
    void createDefault_createsValidDungeon() {
        Dungeon dungeon = Dungeon.createDefault();

        assertNotNull(dungeon);
        assertNotNull(dungeon.grid());
        assertEquals(10, dungeon.grid().width());
        assertEquals(10, dungeon.grid().height());
    }

    @Test
    void createDefault_placesEntryAndTreasureTiles() {
        Dungeon dungeon = Dungeon.createDefault();

        Cell entryCell = dungeon.grid().cellAt(dungeon.entry());
        Cell treasureCell = dungeon.grid().cellAt(dungeon.treasure());

        assertTrue(entryCell.tile() instanceof EntryTile);
        assertTrue(treasureCell.tile() instanceof TreasureTile);
    }

    @Test
    void create_throwsExceptionIfEntryOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () ->
                Dungeon.create(5, 5, new Position(10, 0), new Position(4, 4))
        );
    }

    @Test
    void create_throwsExceptionIfTreasureOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () ->
                Dungeon.create(5, 5, new Position(0, 0), new Position(5, 5))
        );
    }
}