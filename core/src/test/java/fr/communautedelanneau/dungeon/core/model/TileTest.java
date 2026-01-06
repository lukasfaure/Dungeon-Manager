package fr.communautedelanneau.dungeon.core.model;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

class TileTest {

    @Test
    @DisplayName("EntryTile : devrait être traversable et avoir le bon coût")
    void testEntryTile() {
        // Given
        int expectedCost = 5;
        EntryTile tile = new EntryTile(expectedCost);

        // When/Then
        assertEquals("EntryTile", tile.type(), "Le type devrait être EntryTile");
        assertTrue(tile.isWalkable(), "L'entrée devrait être traversable");
        assertEquals(expectedCost, tile.cost(), "Le coût devrait être conservé");
    }

    @Test
    @DisplayName("FloorTile : devrait être traversable et avoir le bon coût")
    void testFloorTile() {
        // Given
        int expectedCost = 1;
        FloorTile tile = new FloorTile(expectedCost);

        // When/Then
        assertEquals("FloorTile", tile.type());
        assertTrue(tile.isWalkable());
        assertEquals(expectedCost, tile.cost());
    }

    @Test
    @DisplayName("TreasureTile : devrait être traversable et avoir le bon coût")
    void testTreasureTile() {
        // Given
        int expectedCost = 10;
        TreasureTile tile = new TreasureTile(expectedCost);

        // When/Then
        assertEquals("TreasureTile", tile.type());
        assertTrue(tile.isWalkable());
        assertEquals(expectedCost, tile.cost());
    }

    @Test
    @DisplayName("WallTile : NE devrait PAS être traversable")
    void testWallTile() {
        // Given
        int expectedCost = 100; // Le coût existe même si on ne peut pas marcher dessus
        WallTile tile = new WallTile(expectedCost);

        // When/Then
        assertEquals("WallTile", tile.type());
        assertFalse(tile.isWalkable(), "Un mur ne devrait pas être traversable");
        assertEquals(expectedCost, tile.cost());
    }

    @Test
    @DisplayName("TrapTile : test sans effets, vérification des dégâts et traversabilité")
    void testTrapTile() {
        // Given
        int damage = 50;
        int cost = 2;
        // Astuce : On passe une liste vide pour ignorer la logique des effets pour l'instant
        TrapTile tile = new TrapTile(damage, cost, Collections.emptyList());

        // When/Then
        assertEquals("TrapTile", tile.type());
        assertTrue(tile.isWalkable(), "Un piège est généralement traversable (pour se déclencher)");
        assertEquals(cost, tile.cost());
        assertEquals(damage, tile.damage());
        
        // Vérification que la liste est bien vide (et non null)
        assertNotNull(tile.effects());
        assertTrue(tile.effects().isEmpty());
    }
}