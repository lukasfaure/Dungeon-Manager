package fr.communautedelanneau.dungeon.core.edit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class EditResultTest {

    @Test
    void shouldStoreMessageAndSuccessStatus() {
        // GIVEN
        String expectedMessage = "Test Message";
        boolean expectedSuccess = true;

        // WHEN
        EditResult result = new EditResult(expectedMessage, expectedSuccess);

        // THEN
        assertTrue(result.success, "Le statut success doit être true");
        assertEquals(expectedMessage, result.message, "Le message doit être identique");
    }

    @Test
    void shouldStoreFailureStatus() {
        // GIVEN
        EditResult result = new EditResult("Erreur", false);

        // THEN
        assertFalse(result.success, "Le statut success doit être false");
    }
}