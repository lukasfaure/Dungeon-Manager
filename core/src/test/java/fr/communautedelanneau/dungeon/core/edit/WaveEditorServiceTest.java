package fr.communautedelanneau.dungeon.core.edit;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;
import fr.communautedelanneau.dungeon.core.model.hero.Gandalf;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaveEditorServiceTest {

    private WaveEditorService waveEditor;
    private Dungeon dungeon;

    @BeforeEach
    void setUp() {
        // Initialisation avec un donjon par défaut
        dungeon = Dungeon.createDefault();
        waveEditor = new WaveEditorService(dungeon);
    }

    @Test
    void testAddHeroAragorn() {
        waveEditor.addHero("aragorn");
        waveEditor.createWave();
        assertEquals(1, waveEditor.getWaveManager().getWaitingQueueSize(), "La vague devrait contenir 1 Aragorn après validation");
    }

    @Test
    void testAddMultipleHeroes() {
        // les trois types de héros
        waveEditor.addHero("aragorn");
        waveEditor.addHero("gimli");
        waveEditor.addHero("gandalf");
        
        waveEditor.createWave();
        
        assertEquals(3, waveEditor.getWaveManager().getWaitingQueueSize(), "La vague devrait contenir 3 héros au total");
    }

    @Test
    void testAddUnknownHero() {
        // type inexistant
        waveEditor.addHero("sauron");
        
        waveEditor.createWave();
        
        assertEquals(0, waveEditor.getWaveManager().getWaitingQueueSize(), "Aucun héros ne devrait être ajouté si le type est inconnu");
    }

    @Test
    void testCreateWave() {
        waveEditor.addHero("aragorn");
        waveEditor.createWave();
        
        // Si on appelle createWave une seconde fois sans rien ajouter -> currentWave va être vidé donc on ajoute rien dans la vague
        waveEditor.createWave();
        assertEquals(1, waveEditor.getWaveManager().getWaitingQueueSize(), "le brouillon vidé après l'appel à createWave");
    }

    @Test
    void testNextTurn() {
        waveEditor.addHero("aragorn");
        waveEditor.createWave();
        //tour suivant
        waveEditor.playNextTurn();
        // On vérifie que le héros a spawn à l'entrée (0,0)
        assertNotNull(dungeon.grid().cellAt(new Position(0,0)).getOccupant(), "Le héros devrait être apparu sur la grille après le premier tour");
    }

    @Test
    void testSequentialSpawn() {
        //vague de 2 héros
        waveEditor.addHero("aragorn"); 
        waveEditor.addHero("gimli");
        waveEditor.createWave();

        //Premier NextTurn : Aragorn spawn en (0,0)
        waveEditor.playNextTurn();
        
        Object occupantTour1 = dungeon.grid().cellAt(new Position(0, 0)).getOccupant();
        assertTrue(occupantTour1 instanceof Aragorn, "Le premier héros (Aragorn) devrait être en (0,0)");

        // Second NextTurn :
        // Si l'ia fait bouger Aragorn, Gimli prend la place.
        // Si Aragorn est bloqué ou ne bouge pas, Gimli attend.
        waveEditor.playNextTurn();
        
        Object occupantTour2 = dungeon.grid().cellAt(new Position(0, 0)).getOccupant();
        
        // On vérifie si Gimli a réussi à entrer
        if (occupantTour2 instanceof Gimli) {
            System.out.println("Succès : Gimli a pris la place en (0,0) après le mouvement d'Aragorn.");
        } else if (occupantTour2 instanceof Aragorn) {
            System.out.println("Attente : Aragorn n'a pas bougé, Gimli attend toujours dans la file.");
        }
    }
}