package fr.communautedelanneau.dungeon.core.model;

import fr.communautedelanneau.dungeon.core.model.strategy.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class DefaultExpansionStrategyTest {

    private DefaultExpansionStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new DefaultExpansionStrategy();
    }

    @Test
    void testGetCostReturnsCorrectValue() {
        assertEquals(800, strategy.getCost(), "Le coût d'expansion devrait être de 120.");
    }

    @Test
    void testGetSizeIncrementsByTwo() {
        int initialSize = 16;
        int expectedSize = 18;
        assertEquals(expectedSize, strategy.getSize(initialSize), "La taille devrait augmenter de 2.");
    }

    @Test
    void testGetReducedSizeDecrementsByTwo() {
        int initialSize = 16;
        int expectedSize = 14;
        assertEquals(expectedSize, strategy.getReducedSize(initialSize), "La taille devrait diminuer de 2.");
    }
}
