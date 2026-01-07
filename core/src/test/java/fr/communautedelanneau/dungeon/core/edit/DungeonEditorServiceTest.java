package fr.communautedelanneau.dungeon.core.edit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

class DungeonEditorServiceTest {

    private Dungeon dungeon;
    private BudgetManager budgetManager;
    private DungeonEditorService editorService;

    @BeforeEach
    void setUp() {
        // On utilise ton Dungeon.createDefault() qui met l'entrée en (0,0) et le trésor en (31,31)
        dungeon = Dungeon.createDefault();
        budgetManager = new BudgetManager(1000);
        editorService = new DungeonEditorService(dungeon, budgetManager);
    }

    // --- TESTS SUR L'ENTRÉE (ENTRY) ---

    @Test
    void place_Entry_ShouldMoveEntryAndClearOldPosition() {
        // GIVEN
        Position oldEntryPos = dungeon.entry(); 
        Position newEntryPos = new Position(5, 5); 

        // WHEN
        EditResult result = editorService.place("entry", newEntryPos);

        // THEN
        assertTrue(result.success);
        
        // La nouvelle case est une entrée
        assertEquals("EntryTile", dungeon.grid().cellAt(newEntryPos).getTile().type());
        
        // L'ancienne case est redevenue du sol
        assertEquals("FloorTile", dungeon.grid().cellAt(oldEntryPos).getTile().type());
        
        // Le modèle Dungeon est à jour
        assertEquals(newEntryPos, dungeon.entry());
    }

    // --- TESTS SUR LE TRÉSOR (TREASURE) ---

    @Test
    void place_Treasure_ShouldMoveTreasureAndClearOldPosition() {
        // GIVEN
        Position oldTreasurePos = dungeon.treasure();
        Position newTreasurePos = new Position(10, 10);

        // WHEN
        EditResult result = editorService.place("treasure", newTreasurePos);

        // THEN
        assertTrue(result.success);
        assertEquals("TreasureTile", dungeon.grid().cellAt(newTreasurePos).getTile().type());
        assertEquals("FloorTile", dungeon.grid().cellAt(oldTreasurePos).getTile().type());
        assertEquals(newTreasurePos, dungeon.treasure());
    }

    // --- TESTS SUR LES RÈGLES ET ERREURS ---

    @Test
    void place_ShouldFail_IfTargetIsNotFloor() {
        // GIVEN
        Position wallPos = new Position(2, 2);
        dungeon.grid().cellAt(wallPos).setTile(new WallTile()); // On met un mur pour bloquer

        // WHEN
        EditResult result = editorService.place("entry", wallPos);

        // THEN
        assertFalse(result.success);
        assertTrue(result.message.contains("Déjà un objet"));
    }

    @Test
    void place_ShouldFail_IfPositionIsOutOfBounds() {
        // GIVEN
        Position invalidPos = new Position(100, 100); // Hors limite

        // WHEN
        EditResult result = editorService.place("wall", invalidPos);

        // THEN
        assertFalse(result.success);
        assertTrue(result.message.contains("Position invalide"));
    }
}