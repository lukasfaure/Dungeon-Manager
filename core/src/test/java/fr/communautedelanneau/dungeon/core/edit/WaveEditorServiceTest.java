package fr.communautedelanneau.dungeon.core.edit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Aragorn;
import fr.communautedelanneau.dungeon.core.model.hero.Gimli;
import fr.communautedelanneau.dungeon.core.score.ScoreService;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;

class WaveEditorServiceTest {

    private WaveEditorService waveEditor;
    private Dungeon dungeon;

    @BeforeEach
    void setUp() {
        dungeon = Dungeon.createDefault();
        waveEditor = new WaveEditorService(dungeon);
    }

    @Test
    void testAddHeroAragorn() {
        waveEditor.addHero("aragorn");
        waveEditor.createWave();
        assertEquals(1, waveEditor.getWaveManager().getWaitingQueueSize(),
                "La vague devrait contenir 1 Aragorn après validation");
    }

    @Test
    void testAddMultipleHeroes() {
        waveEditor.addHero("aragorn");
        waveEditor.addHero("gimli");
        waveEditor.addHero("gandalf");

        waveEditor.createWave();

        assertEquals(3, waveEditor.getWaveManager().getWaitingQueueSize(),
                "La vague devrait contenir 3 héros au total");
    }

    @Test
    void testAddUnknownHero() {
        waveEditor.addHero("sauron");
        waveEditor.createWave();

        assertEquals(0, waveEditor.getWaveManager().getWaitingQueueSize(),
                "Aucun héros ne devrait être ajouté si le type est inconnu");
    }

    @Test
    void testCreateWaveDraftIsCleared() {
        waveEditor.addHero("aragorn");
        waveEditor.createWave();

        // deuxième validation sans ajout => ne doit rien ajouter
        waveEditor.createWave();

        assertEquals(1, waveEditor.getWaveManager().getWaitingQueueSize(),
                "Le brouillon doit être vidé après createWave");
    }

    @Test
    void testNextTurn_spawnsHeroAtEntry() {
        waveEditor.addHero("aragorn");
        waveEditor.createWave();

        waveEditor.playNextTurn();

        assertNotNull(dungeon.grid().cellAt(new Position(0, 0)).getOccupant(),
                "Le héros devrait être apparu sur la grille après le premier tour");
    }

    @Test
    void testSequentialSpawn_entryEventuallyChangesOrQueueDecreases() {
        waveEditor.addHero("aragorn");
        waveEditor.addHero("gimli");
        waveEditor.createWave();

        // Tour 1 : Aragorn spawn en entrée
        waveEditor.playNextTurn();

        Object occ1 = dungeon.grid().cellAt(new Position(0, 0)).getOccupant();
        assertTrue(occ1 instanceof Aragorn, "Le premier héros (Aragorn) devrait être en (0,0)");

        int waitingAfterTurn1 = waveEditor.getWaveManager().getWaitingQueueSize();
        assertEquals(1, waitingAfterTurn1, "Après le 1er tour, il doit rester 1 héros dans la file");

        // Tour 2 : soit Aragorn bouge et Gimli spawn, soit Aragorn ne bouge pas et la file reste inchangée
        waveEditor.playNextTurn();

        Object occ2 = dungeon.grid().cellAt(new Position(0, 0)).getOccupant();
        int waitingAfterTurn2 = waveEditor.getWaveManager().getWaitingQueueSize();

        boolean gimliSpawned = (occ2 instanceof Gimli);
        boolean stillWaiting = (occ2 instanceof Aragorn && waitingAfterTurn2 == 1);

        assertTrue(gimliSpawned || stillWaiting,
                "Au tour 2 : soit Gimli spawn (entrée prise), soit Aragorn n'a pas bougé et Gimli attend (file inchangée)");
    }

    // -----------------------------
    // Tests score / WaveSummary
    // -----------------------------

    @Test
    void testGetWaveSummary_doesNotThrow_andIsConsistentWithScoreService() {
        // même sans vague créée, on doit pouvoir obtenir un summary cohérent (score calculable)
        WaveSummary summary = assertDoesNotThrow(() -> waveEditor.getWaveSummary());

        assertNotNull(summary, "WaveSummary ne doit pas être null");
        assertNotNull(summary.result(), "WaveResult ne doit pas être null");

        int expected = new ScoreService().computeScore(summary.result());
        assertEquals(expected, summary.score(), "Le score doit être cohérent avec ScoreService");
    }

    @Test
    void testScoreIncreasesAfterSomeTurnsBecauseExplorationIncreases() {
        waveEditor.addHero("aragorn");
        waveEditor.createWave();

        int scoreBefore = waveEditor.getWaveSummary().score();

        waveEditor.playNextTurn(); // spawn => explorationPoints++

        int scoreAfter = waveEditor.getWaveSummary().score();

        assertTrue(scoreAfter >= scoreBefore,
                "Le score ne devrait pas diminuer après un tour (au minimum exploration augmente)");
        assertTrue(scoreAfter > scoreBefore,
                "Après le 1er tour, le score devrait augmenter grâce à l'exploration (spawn = +1)");
    }
}
