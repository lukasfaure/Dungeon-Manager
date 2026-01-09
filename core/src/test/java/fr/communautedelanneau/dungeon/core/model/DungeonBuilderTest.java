package fr.communautedelanneau.dungeon.core.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DungeonBuilderTest {

    @Test
    void testDefaultBuild() {
        Dungeon dungeon = DungeonBuilder.create().build();
        
        assertEquals(8, dungeon.grid().width());
        assertEquals(8, dungeon.grid().height());
        assertEquals(new Position(0, 0), dungeon.entry());
        assertEquals(new Position(7, 7), dungeon.treasure());
    }

    @Test
    void testCustomSize() {
        Dungeon dungeon = DungeonBuilder.create()
            .size(10, 15)
            .build();
        
        assertEquals(10, dungeon.grid().width());
        assertEquals(15, dungeon.grid().height());
    }

    @Test
    void testCustomEntryAndTreasure() {
        Dungeon dungeon = DungeonBuilder.create()
            .size(5, 5)
            .entry(new Position(1, 1))
            .treasure(new Position(3, 3))
            .build();
        
        assertEquals(new Position(1, 1), dungeon.entry());
        assertEquals(new Position(3, 3), dungeon.treasure());
    }

    @Test
    void testInvalidSize() {
        assertThrows(IllegalArgumentException.class, () -> {
            DungeonBuilder.create().size(0, 5).build();
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            DungeonBuilder.create().size(5, -1).build();
        });
    }

    @Test
    void testEntryOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> {
            DungeonBuilder.create()
                .size(5, 5)
                .entry(new Position(10, 10))
                .build();
        });
    }

    @Test
    void testTreasureOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> {
            DungeonBuilder.create()
                .size(5, 5)
                .treasure(new Position(-1, 2))
                .build();
        });
    }

    @Test
    void testEntryAndTreasureSamePosition() {
        assertThrows(IllegalArgumentException.class, () -> {
            DungeonBuilder.create()
                .size(5, 5)
                .entry(new Position(2, 2))
                .treasure(new Position(2, 2))
                .build();
        });
    }

    @Test
    void testFluentInterface() {
        DungeonBuilder builder = DungeonBuilder.create();
        assertSame(builder, builder.size(10, 10));
        assertSame(builder, builder.entry(new Position(0, 0)));
        assertSame(builder, builder.treasure(new Position(9, 9)));
        
        Dungeon dungeon = builder.build();
        assertNotNull(dungeon);
    }
}
