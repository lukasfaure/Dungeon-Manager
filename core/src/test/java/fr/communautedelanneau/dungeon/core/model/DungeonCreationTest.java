package fr.communautedelanneau.dungeon.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;

class DungeonCreationTest {

    @Test
    void createDefault_createsValidDungeon() {
        Dungeon dungeon = Dungeon.createDefault();

        assertNotNull(dungeon);
        assertNotNull(dungeon.grid());
        assertEquals(32, dungeon.grid().width());
        assertEquals(32, dungeon.grid().height());
    }

    @Test
    void createDefault_placesEntryAndTreasureTiles() {
        Dungeon dungeon = Dungeon.createDefault();

        Cell entryCell = dungeon.grid().cellAt(dungeon.entry());
        Cell treasureCell = dungeon.grid().cellAt(dungeon.treasure());

        assertTrue(entryCell.getTile() instanceof EntryTile);
        assertTrue(treasureCell.getTile() instanceof TreasureTile);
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