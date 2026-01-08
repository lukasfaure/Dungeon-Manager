package fr.communautedelanneau.dungeon.core.app;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.model.Position;

class GameFacadePhaseTest {

    @BeforeEach
    void resetSingletonState() {
        // IMPORTANT : GameFacade est un Singleton -> on remet à zéro entre tests.
        // Si tu n'as pas de méthode pour ça, cf. section 2 (mini patch).
        GameFacade.resetInstanceForTests();
    }

    @Test
    void place_isBlockedWhenWaveRunning() {
        GameFacade facade = GameFacade.getInstance();

        // Pré-conditions : en édition on peut placer
        EditResult ok = facade.place("wall", new Position(1, 1));
        assertTrue(ok.success, "En phase EDITING, place doit réussir");

        // Lance la vague
        EditResult start = facade.startWave();
        assertTrue(start.success, "La vague doit pouvoir démarrer dans ce test (sinon trésor inaccessible)");

        // Pendant la vague : édition bloquée
        EditResult blocked = facade.place("wall", new Position(2, 2));
        assertFalse(blocked.success, "Pendant WAVE_RUNNING, place doit être bloqué");
        assertTrue(blocked.message.toLowerCase().contains("impossible"), "Message d'erreur attendu");
    }

    @Test
    void editing_isAllowedAgainAfterReset() {
        GameFacade facade = GameFacade.getInstance();

        // Démarre une vague (si possible)
        EditResult start = facade.startWave();
        assertTrue(start.success, "La vague doit pouvoir démarrer dans ce test");

        // Bloqué pendant la vague
        EditResult blocked = facade.remove(new Position(1, 1));
        assertFalse(blocked.success, "Pendant WAVE_RUNNING, remove doit être bloqué");

        // Reset -> retour à l'édition
        facade.reset();

        EditResult ok = facade.place("wall", new Position(3, 3));
        assertTrue(ok.success, "Après reset, on doit pouvoir éditer à nouveau");
    }
}
