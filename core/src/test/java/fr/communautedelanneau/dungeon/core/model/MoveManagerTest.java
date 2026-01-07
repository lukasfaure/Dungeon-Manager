package fr.communautedelanneau.dungeon.core.model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;

class MoveManagerTest {

    private Dungeon dungeon;
    private MoveManager moveManager;
    private Aragorn aragorn;
    private Gimli gimli;

    @BeforeEach
    void setUp() {
        // Convention projet : donjon 32x32
        dungeon = Dungeon.createDefault();
        moveManager = new MoveManager(dungeon);

        aragorn = new Aragorn();
        gimli = new Gimli();
    }

    @Test
    void testDeplacementSimpleAragorn() {
        Position depart = new Position(1, 1);
        dungeon.grid().cellAt(depart).setOccupant(aragorn);

        // (1,1) -> (2,1)
        boolean aBouge = moveManager.moveHero(aragorn, 1, 0);

        assertTrue(aBouge, "Aragorn devrait pouvoir bouger sur une case walkable vide");
        assertNull(dungeon.grid().cellAt(depart).getOccupant(), "L'ancienne case doit être vidée");
        assertEquals(aragorn, dungeon.grid().cellAt(new Position(2, 1)).getOccupant(), "Aragorn doit être en (2,1)");
    }

    @Test
    void testDeplacementHorsGrilleGimli() {
        Position bord = new Position(0, 0);
        dungeon.grid().cellAt(bord).setOccupant(gimli);

        boolean aBouge = moveManager.moveHero(gimli, -1, 0);

        assertFalse(aBouge, "Gimli ne doit pas pouvoir sortir de la grille");
        assertEquals(gimli, dungeon.grid().cellAt(bord).getOccupant(), "Gimli doit rester sur sa case d'origine");
    }

    @Test
    void testCollisionEntreHeros() {
        dungeon.grid().cellAt(new Position(1, 1)).setOccupant(gimli);
        dungeon.grid().cellAt(new Position(2, 1)).setOccupant(aragorn);

        // Gimli essaye d'aller sur la case occupée par Aragorn
        boolean gimliBouge = moveManager.moveHero(gimli, 1, 0);

        assertFalse(gimliBouge, "Un héros ne peut pas entrer sur une case déjà occupée par un autre héros");
        assertEquals(gimli, dungeon.grid().cellAt(new Position(1, 1)).getOccupant());
        assertEquals(aragorn, dungeon.grid().cellAt(new Position(2, 1)).getOccupant());
    }

    @Test
    void testVagueMouvementFluide() {
        // On se place loin des bords pour éviter les blocages
        Position posGimli = new Position(10, 10);
        Position posAragorn = new Position(11, 10);

        dungeon.grid().cellAt(posGimli).setOccupant(gimli);
        dungeon.grid().cellAt(posAragorn).setOccupant(aragorn);

        // "vague": leader puis suiveur
        List<Hero> vague = List.of(aragorn, gimli);

        for (Hero h : vague) {
            moveManager.moveHero(h, 1, 0);
        }

        assertEquals(aragorn, dungeon.grid().cellAt(new Position(12, 10)).getOccupant(),
                "Aragorn doit avancer en (12,10)");
        assertEquals(gimli, dungeon.grid().cellAt(new Position(11, 10)).getOccupant(),
                "Gimli doit suivre en (11,10)");
        assertTrue(dungeon.grid().cellAt(new Position(10, 10)).isEmpty(),
                "La case de départ de la vague doit être vide");
    }
    @Test
    void testEntrerSurPiegeInfligeDesDegats() {
        // Arrange
        Position depart = new Position(1, 1);
        Position piege = new Position(2, 1);

        dungeon.grid().cellAt(depart).setOccupant(aragorn);

        // Place une TrapTile sur la case d'arrivée
        // ⚠️ adapte le constructeur si besoin

        dungeon.grid().cellAt(piege).setTile(new TrapTile());

        int hpAvant = aragorn.getHp();

        // Act
        boolean aBouge = moveManager.moveHero(aragorn, 1, 0);

        // Assert
        assertTrue(aBouge, "Le héros doit pouvoir entrer sur une TrapTile (walkable)");
        assertEquals(aragorn, dungeon.grid().cellAt(piege).getOccupant(), "Aragorn doit être sur la case piège");
        assertEquals(Math.max(0, hpAvant - 10), aragorn.getHp(), "Aragorn doit perdre 10 HP en entrant sur le piège");
    }

    @Test
    void testPiegeEstConsommeEtDevientSolApresPassage() {
        // Arrange
        Position depart = new Position(5, 5);
        Position posPiege = new Position(6, 5); // Juste à droite

        dungeon.grid().cellAt(depart).setOccupant(aragorn);
        dungeon.grid().cellAt(posPiege).setTile(new TrapTile());

        // Vérification pré-condition : on est bien sûr qu'il y a un piège
        assertTrue(dungeon.grid().cellAt(posPiege).getTile() instanceof TrapTile, 
            "La case cible doit contenir un piège avant le mouvement");

        // Act
        moveManager.moveHero(aragorn, 1, 0);

        // Assert
        Tile tileApresPassage = dungeon.grid().cellAt(posPiege).getTile();

        // 1. Le héros est bien sur la case
        assertEquals(aragorn, dungeon.grid().cellAt(posPiege).getOccupant());

        // 2. La tuile n'est plus un piège
        assertFalse(tileApresPassage instanceof TrapTile, 
            "Le piège doit avoir disparu");

        // 3. La tuile est devenue un sol (si ta factory crée bien des FloorTile)
        // Tu peux utiliser instanceof ou .type() selon ton implémentation
        assertEquals("FloorTile", tileApresPassage.type(), 
            "Le piège doit être remplacé par un sol");
    }
}