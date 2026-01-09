package fr.communautedelanneau.dungeon.core.ai;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;

class HeroAiServiceTest {

    private Dungeon dungeon;
    private MoveManager moveManager;

    @BeforeEach
    void setup() {
        dungeon = Dungeon.createDefault(); // 8x8 par défaut
        moveManager = new MoveManager(dungeon);
    }

        @Test
        void step_movesHeroCloserToTreasure() {
            Aragorn hero = new Aragorn();
            Position start = new Position(1, 1);
            dungeon.grid().cellAt(start).setOccupant(hero);

            // Vérifie s'il y a au moins un trésor sur la carte !
            // Si le BFS ne trouve pas de cible, il renvoie 'from', donc 'moved' sera false.
            
            HeroAiService ai = new HeroAiService(dungeon, moveManager, new BfsStrategy());
            boolean moved = ai.step(hero); 
            
            // Si moved est false ici, le BFS a fini son travail mais n'a rien trouvé.
            assertTrue(moved, "Le héros aurait dû trouver une cible et bouger");
        }
        //buff
    private static Position findHero(Dungeon dungeon, Aragorn hero) {
        Grid grid = dungeon.grid();
        for (int y = 0; y < grid.height(); y++) {
            for (int x = 0; x < grid.width(); x++) {
                // On récupère l'occupant sans créer de Position d'abord si possible
                // ou on vérifie si cellAt utilise des coordonnées x,y
                Position p = new Position(x, y); 
                if (grid.cellAt(p).getOccupant() == hero) {
                    return p;
                }
            }
        }
        throw new AssertionError("Hero not found in dungeon");
    }
}
