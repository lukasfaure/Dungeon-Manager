package fr.communautedelanneau.dungeon.core.persistence.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

class CellSaveDtoTest {

    @Test
    void constructor_sets_fields() {
        TileSaveDto tile = new FloorTileDto();
        MonsterSaveDto monster = new MonsterSaveDto();
        CellSaveDto c = new CellSaveDto(4, 7, tile, monster);

        assertEquals(4, c.x);
        assertEquals(7, c.y);
        assertSame(tile, c.tile);
    }

    @Test
    void default_constructor_exists_for_jackson() {
        CellSaveDto c = new CellSaveDto();
        assertNotNull(c);
    }
}

