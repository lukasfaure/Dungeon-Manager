package fr.communautedelanneau.dungeon.core.edit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;

class WaveEditorServiceConnectivityTest {

    private Dungeon dungeon;
    private DungeonEditorService editor;
    private WaveEditorService waveEditor;

    @BeforeEach
    void setUp() {
        dungeon = Dungeon.create(5, 5, new Position(0, 0), new Position(4, 4));
        editor = new DungeonEditorService(dungeon, new BudgetManager(1000));
        waveEditor = new WaveEditorService(dungeon);
    }

    @Test
    void cannotStartWaveIfTreasureIsUnreachable() {
        /*
         * On bloque complètement l'entrée (0,0)
         *
         * E # .
         * # # .
         * . . T
         */

        editor.place("wall", new Position(1, 0));
        editor.place("wall", new Position(0, 1));
        editor.place("wall", new Position(1, 1));

        // Préparation de la vague
        waveEditor.prepareLevelWave(1);

        // Tentative de lancement
        waveEditor.startNewWave();

        // Aucun héros ne doit avoir été ajouté
        assertEquals(
                0,
                waveEditor.getWaveManager().getWaitingQueueSize(),
                "La vague ne doit pas démarrer si le trésor est inaccessible"
        );
    }
}
