package fr.communautedelanneau.dungeon.core.persistence.dto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

class DungeonSaveDtoTest {

    @Test
    void constructor_sets_fields() {
        PositionDto entry = new PositionDto(0, 0);
        PositionDto treasure = new PositionDto(9, 9);
        MonsterSaveDto monster = new MonsterSaveDto();
        List<CellSaveDto> cells = List.of(new CellSaveDto(0, 0, new EntryTileDto(), monster));

        DungeonSaveDto dto = new DungeonSaveDto(10, 10, entry, treasure, cells);

        assertEquals(10, dto.width);
        assertEquals(10, dto.height);
        assertEquals(entry, dto.entry);
        assertEquals(treasure, dto.treasure);
        assertEquals(1, dto.cells.size());
    }

    @Test
    void default_constructor_exists_for_jackson() {
        DungeonSaveDto dto = new DungeonSaveDto();
        assertNotNull(dto);
    }
}
