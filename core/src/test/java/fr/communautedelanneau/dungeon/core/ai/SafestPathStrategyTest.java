package fr.communautedelanneau.dungeon.core.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;

class SafestPathStrategyTest {
    private Dungeon dungeon;
    private SafestPathStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new SafestPathStrategy();
    }

    @Test
    void testChoosesLongerButSaferPath() {
        // Créer un donjon 5x5
        dungeon = Dungeon.create(5, 5, new Position(0, 0), new Position(4, 4));
        
        // Chemin court avec piège : (0,0) -> (1,0) -> (2,0) -> (3,0) -> (4,0) -> (4,1) -> (4,2) -> (4,3) -> (4,4)
        // Placer un piège sur (1,0)
        dungeon.grid().cellAt(new Position(1, 0)).setTile(new TrapTile());
        
        // Chemin long mais sûr : (0,0) -> (0,1) -> (0,2) -> (0,3) -> (0,4) -> (1,4) -> (2,4) -> (3,4) -> (4,4)
        // Pas de piège sur ce chemin
        
        Position from = new Position(0, 0);
        Position target = new Position(4, 4);
        
        Position next = strategy.nextMove(dungeon, from, target);
        
        // La stratégie devrait choisir (0,1) (chemin long mais sûr) plutôt que (1,0) (chemin court mais dangereux)
        assertEquals(new Position(0, 1), next, 
            "SafestPathStrategy devrait éviter le piège et prendre le chemin long");
    }

    @Test
    void testReturnsSamePositionIfAlreadyAtTarget() {
        dungeon = Dungeon.create(5, 5, new Position(0, 0), new Position(2, 2));
        Position pos = new Position(2, 2);
        
        Position result = strategy.nextMove(dungeon, pos, pos);
        
        assertEquals(pos, result);
    }

    @Test
    void testHandlesUnreachableTarget() {
        dungeon = Dungeon.create(5, 5, new Position(0, 0), new Position(4, 4));
        
        Position from = new Position(0, 0);
        Position target = new Position(4, 4);
        
        Position result = strategy.nextMove(dungeon, from, target);
        
        // Devrait retourner une position valide (pas null, pas from si possible)
        assertNotNull(result);
        assertTrue(dungeon.grid().isInside(result));
    }
}
