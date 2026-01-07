package fr.communautedelanneau.dungeon.core.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;

class HeroAiServiceDijkstraTest {

    private Dungeon dungeon;
    private MoveManager moveManager;

    @BeforeEach
    void setup() {
        dungeon = Dungeon.create(5, 3, new Position(0, 1), new Position(4, 1));
        moveManager = new MoveManager(dungeon);

        for (int y = 0; y < dungeon.grid().height(); y++) {
            for (int x = 0; x < dungeon.grid().width(); x++) {
                dungeon.grid().cellAt(new Position(x, y)).setTile(new FloorTile(0));
            }
        }
    }

    @Test
    void dijkstra_reachesTreasure_withoutSteppingOnHighTrap() {
        Aragorn hero = new Aragorn();
        Position start = new Position(0, 1);
        dungeon.grid().cellAt(start).setOccupant(hero);

        Position trapPos = new Position(2, 1);
        dungeon.grid().cellAt(trapPos).setTile(new TrapTile(50, 0));

        HeroAiService ai = new HeroAiService(dungeon, moveManager, new DijkstraStrategy());

        // On simule plusieurs tours
        boolean steppedOnTrap = false;
        int maxSteps = 30;

        for (int i = 0; i < maxSteps; i++) {
            Position current = findHero(dungeon, hero);
            if (current.equals(trapPos)) {
                steppedOnTrap = true;
                break;
            }
            if (current.equals(dungeon.treasure())) {
                break;
            }
            boolean moved = ai.step(hero);
            assertTrue(moved, "Le héros devrait continuer à avancer tant qu'il n'est pas bloqué");
        }

        Position end = findHero(dungeon, hero);
        assertEquals(dungeon.treasure(), end, "Le héros devrait atteindre le trésor");
        assertFalse(steppedOnTrap, "Dijkstra devrait éviter la case piège si un détour existe");
    }

    private static Position findHero(Dungeon dungeon, Aragorn hero) {
        Grid grid = dungeon.grid();
        for (int y = 0; y < grid.height(); y++) {
            for (int x = 0; x < grid.width(); x++) {
                Position p = new Position(x, y);
                if (grid.cellAt(p).getOccupant() == hero) return p;
            }
        }
        throw new AssertionError("Hero not found in dungeon");
    }
}
