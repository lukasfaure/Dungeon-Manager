package fr.communautedelanneau.dungeon.core.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class GridTest {

    @Test
    void isInside_returnsTrueForValidPositions() {
        Grid grid = new Grid(3, 2);

        assertTrue(grid.isInside(new Position(0, 0)));
        assertTrue(grid.isInside(new Position(2, 1)));
    }

    @Test
    void isInside_returnsFalseForOutOfBoundsPositions() {
        Grid grid = new Grid(3, 2);

        assertFalse(grid.isInside(new Position(-1, 0)));
        assertFalse(grid.isInside(new Position(0, -1)));
        assertFalse(grid.isInside(new Position(3, 0)));
        assertFalse(grid.isInside(new Position(0, 2)));
    }

    @Test
    void cellAt_returnsCellInsideGrid() {
        Grid grid = new Grid(2, 2);

        Cell cell = grid.cellAt(new Position(1, 1));

        assertNotNull(cell);
    }

    @Test
    void cellAt_throwsExceptionWhenOutOfBounds() {
        Grid grid = new Grid(2, 2);

        assertThrows(IllegalArgumentException.class,
                () -> grid.cellAt(new Position(2, 0)));
    }
}