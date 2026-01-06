package fr.communautedelanneau.dungeon.core.model;

import fr.communautedelanneau.dungeon.core.model.hero.*;
import fr.communautedelanneau.dungeon.core.model.tile.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

class CellTest{
    private Cell cell;
    private Position initialPosition;
    private Tile initialTile;
    private Hero hero;

    @BeforeEach
    void setUp() {
        initialPosition = new Position(5, 10);
        initialTile = new TestTile();
        cell = new Cell(initialPosition, initialTile);
        hero = new Aragorn(cell); 
    }

    @Test
    void testInitialState() {
        assertEquals(initialPosition, cell.getPosition());
        assertEquals(initialTile, cell.getTile());
        assertTrue(cell.getMonsters().isEmpty());
    }

}