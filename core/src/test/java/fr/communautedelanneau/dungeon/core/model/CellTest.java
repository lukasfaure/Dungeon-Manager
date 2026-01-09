package fr.communautedelanneau.dungeon.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;

class CellTest {
    private Cell cell;
    private Position initialPosition;
    private Tile initialTile;
    private Hero hero;

    @BeforeEach
    void setUp() {
        initialPosition = new Position(5, 10);
        initialTile = new FloorTile();
        cell = new Cell(initialPosition, initialTile);
        hero = new Aragorn(); 
    }

    @Test
    void testInitialState() {
        assertEquals(initialPosition, cell.getPosition());
        assertEquals(initialTile, cell.getTile());
        assertNull(cell.getOccupant(), "Au départ, l'occupant doit être null");
        assertNull(cell.getMonsters());
    }

    @Test
    void testSetOccupant() {
        cell.setOccupant(hero);
        assertEquals(hero, cell.getOccupant(), "L'occupant doit être le héros ajouté");
        assertTrue(cell.getOccupant() instanceof Occupant);
    }


    // MODIFIER CAR MONSTER EST UNIQUE !!!!!!!
    @Test
    void testAddMonster() {
        // On simule l'ajout d'un monstre (supposons que Orc étend Monster)
        // Monster orc = new Orc(); 
        // cell.addMonster(orc);
        
        // assertTrue(cell.getMonsters().contains(orc));
        // assertEquals(1, cell.getMonsters().size());
    }

    @Test
    void testIsEmpty() {
        assertTrue(cell.isEmpty(), "La cellule doit être vide au début");
        cell.setOccupant(hero);
        assertFalse(cell.isEmpty(), "La cellule ne doit plus être vide avec un héros");
    }
}