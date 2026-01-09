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
    void testPrepareLevel1() {
        // Niveau 1 doit préparer 3 héros (Aragorn, Gimli, Gandalf)
        waveEditor.prepareLevelWave(1);
        waveEditor.createWave();
        
        assertEquals(3, waveEditor.getWaveManager().getWaitingQueueSize(), "La vague de niveau 1 devrait contenir exactement 3 héros.");
    }

    @Test
    void testPrepareLevel2() {
        // Niveau 2 doit préparer 6 héros (2 * 3)
        waveEditor.prepareLevelWave(2);
        waveEditor.createWave();
        
        assertEquals(6, waveEditor.getWaveManager().getWaitingQueueSize(), "La vague de niveau 2 devrait contenir exactement 6 héros.");
    }

    @Test
    void testPrepareInvalidLevel() {
        // Niveau 0 ou négatif ne doit rien préparer
        waveEditor.prepareLevelWave(0);
        waveEditor.createWave();
        
        assertEquals(0, waveEditor.getWaveManager().getWaitingQueueSize(), "Un niveau invalide ne doit pas ajouter de héros.");
    }

    @Test
    void testOverwrites() {
        // Vérifie que choisir un niveau écrase la sélection précédente
        waveEditor.prepareLevelWave(1); // 3 héros
        waveEditor.prepareLevelWave(2); // Écrase par 6 héros
        waveEditor.createWave();
        
        assertEquals(6, waveEditor.getWaveManager().getWaitingQueueSize(), "La préparation d'un nouveau niveau doit vider le brouillon précédent.");
    }

    @Test
    void testNextTurn() {
        // Test complet : Préparer -> Créer -> Spawn
        waveEditor.prepareLevelWave(1);
        waveEditor.createWave();
        // Tour 1 : Le premier héros de la liste (Aragorn) doit apparaître
        waveEditor.playNextTurn();
        Object occupant = dungeon.grid().cellAt(new Position(0,0)).getOccupant();
        assertNotNull(occupant, "Un héros doit apparaître en (0,0) après le premier tour.");
        assertTrue(occupant instanceof Aragorn, "Le premier héros à entrer doit être Aragorn.");
    }

    @Test
    void testSequentialSpawnWithLevel() {
        // Avec le niveau 1, on a Aragorn puis Gimli puis Gandalf
        waveEditor.prepareLevelWave(1);
        waveEditor.createWave();

        // Tour 1 : Aragorn entre
        waveEditor.playNextTurn();
        
        // On simule le mouvement du premier héros pour libérer la place
        // (Ou on vérifie simplement la file d'attente)
        assertEquals(2, waveEditor.getWaveManager().getWaitingQueueSize(), "Il doit rester 2 héros en attente après l'entrée du premier.");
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
