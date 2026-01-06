package fr.communautedelanneau.dungeon.core.model;

import fr.communautedelanneau.dungeon.core.model.hero.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MoveManagerTest {
    private Dungeon dungeon;
    private MoveManager moveManager;
    private Aragorn aragorn;
    private Gimli gimli;

    @BeforeEach
    void setUp() {
        // Initialisation d'un donjon de test 5x5 avec entrée en (0,0) et trésor en (4,4)
        dungeon = Dungeon.create(5, 5, new Position(0, 0), new Position(4, 4));
        moveManager = new MoveManager(dungeon);
        
        // Utilisation de tes classes concrètes
        aragorn = new Aragorn(); // 100 HP
        gimli = new Gimli();     // 200 HP
    }

    @Test
    void testDeplacementSimpleAragorn() {
        Position depart = new Position(1, 1);
        dungeon.grid().cellAt(depart).setOccupant(aragorn);
        // Aragorn tente d'aller à droite (1,1) -> (2,1)
        boolean aBouge = moveManager.moveHero(aragorn, 1, 0);

        assertTrue(aBouge, "Aragorn devrait pouvoir bouger sur une case de sol vide");
        assertNull(dungeon.grid().cellAt(depart).getOccupant(), "L'ancienne case (1,1) doit être vidée");
        assertEquals(aragorn, dungeon.grid().cellAt(new Position(2, 1)).getOccupant(), "Aragorn doit être en (2,1)");
    }

    @Test
    void testDeplacementHorsGrilleGimli() {
        Position bord = new Position(0, 0);
        dungeon.grid().cellAt(bord).setOccupant(gimli);
        // Gimli tente de sortir de la grille par la gauche
        boolean aBouge = moveManager.moveHero(gimli, -1, 0);

        assertFalse(aBouge, "Gimli ne doit pas pouvoir sortir de la grille");
        assertEquals(gimli, dungeon.grid().cellAt(bord).getOccupant(), "Gimli doit rester sur sa case d'origine");
    }

    @Test
    void testVagueCollisionEntreHeros() {
        // Gimli est juste derrière Aragorn
        dungeon.grid().cellAt(new Position(0, 0)).setOccupant(gimli);
        dungeon.grid().cellAt(new Position(1, 0)).setOccupant(aragorn);

        // Gimli essaie d'avancer sur la case occupée par Aragorn
        boolean gimliBouge = moveManager.moveHero(gimli, 1, 0);

        assertFalse(gimliBouge, "Gimli ne peut pas occuper la même case qu'Aragorn");
        assertEquals(gimli, dungeon.grid().cellAt(new Position(0, 0)).getOccupant());
        assertEquals(aragorn, dungeon.grid().cellAt(new Position(1, 0)).getOccupant());
    }

    @Test
    void testVagueMouvementFluide() {
        // Préparation de la file : Gimli(0,0) suit Aragorn(1,0)
        dungeon.grid().cellAt(new Position(0, 0)).setOccupant(gimli);
        dungeon.grid().cellAt(new Position(1, 0)).setOccupant(aragorn);

        // Pour faire avancer la vague, on déplace d'abord le leader (Aragorn)
        List<Hero> vague = List.of(aragorn, gimli); 

        for (Hero h : vague) {
            moveManager.moveHero(h, 1, 0);
        }

        // Vérification de la progression de la vague
        assertEquals(aragorn, dungeon.grid().cellAt(new Position(2, 0)).getOccupant(), "Aragorn a ouvert la voie en (2,0)");
        assertEquals(gimli, dungeon.grid().cellAt(new Position(1, 0)).getOccupant(), "Gimli a suivi en (1,0)");
        assertTrue(dungeon.grid().cellAt(new Position(0, 0)).isEmpty(), "La case de départ de la vague est maintenant libre");
    }
}