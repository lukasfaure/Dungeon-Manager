package fr.communautedelanneau.dungeon.core.persistence.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import org.junit.jupiter.api.Test;

class PositionDtoTest {

    @Test
    void record_stores_values() {
        PositionDto p = new PositionDto(2, 3);
        assertEquals(2, p.x());
        assertEquals(3, p.y());
    }

    @Test
    void record_equals_hashcode() {
        assertEquals(new PositionDto(1, 1), new PositionDto(1, 1));
        assertNotEquals(new PositionDto(1, 1), new PositionDto(1, 2));
    }
}
