package fr.communautedelanneau.dungeon.core.persistence.dto;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

class TileSaveDtoTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void serialize_trap_includes_type_and_fields() throws Exception {
        TileSaveDto dto = new TrapTileDto(5,10);

        String json = mapper.writeValueAsString(dto);

        // --- LIGNE DE DEBUG ---
        System.out.println("JSON GÉNÉRÉ : " + json);

        assertTrue(json.contains("\"type\":\"TrapTile\""));
        assertTrue(json.contains("\"cost\":10"));
        assertTrue(json.contains("\"damage\":5"));
    }

    @Test
    void deserialize_trap_creates_trap_subtype() throws Exception {
        String json = """
            {"type":"TrapTile","cost":20,"damage":10}
            """;

        TileSaveDto dto = mapper.readValue(json, TileSaveDto.class);


        assertTrue(json.contains("\"type\":\"TrapTile\""));
        assertTrue(json.contains("\"cost\":20"));
        assertTrue(json.contains("\"damage\":10"));
    }

    @Test
    void deserialize_floor_creates_floor_subtype() throws Exception {
        String json = """
            {"type":"FloorTile","cost":0}
            """;

        TileSaveDto dto = mapper.readValue(json, TileSaveDto.class);
        String back = mapper.writeValueAsString(dto);

        assertInstanceOf(FloorTileDto.class, dto);
        assertTrue(back.contains("\"type\":\"FloorTile\""));
        assertTrue(back.contains("\"cost\":0"));
    }

    @Test
    void deserialize_wall_creates_wall_subtype() throws Exception {
        String json = """
            {"type":"WallTile","cost":3}
            """;

        TileSaveDto dto = mapper.readValue(json, TileSaveDto.class);
        String back = mapper.writeValueAsString(dto);

        assertInstanceOf(WallTileDto.class, dto);
        assertTrue(back.contains("\"type\":\"WallTile\""));
        assertTrue(back.contains("\"cost\":3"));
    }

    @Test
    void deserialize_entry_creates_entry_subtype() throws Exception {
        String json = """
            {"type":"EntryTile","cost":0}
            """;

        TileSaveDto dto = mapper.readValue(json, TileSaveDto.class);
        String back = mapper.writeValueAsString(dto);

        assertInstanceOf(EntryTileDto.class, dto);
        assertTrue(back.contains("\"type\":\"EntryTile\""));
        assertTrue(back.contains("\"cost\":0"));
    }

    @Test
    void deserialize_treasure_creates_treasure_subtype() throws Exception {
        String json = """
            {"type":"TreasureTile","cost":0}
            """;

        TileSaveDto dto = mapper.readValue(json, TileSaveDto.class);
        String back = mapper.writeValueAsString(dto);

        assertInstanceOf(TreasureTileDto.class, dto);
        assertTrue(back.contains("\"type\":\"TreasureTile\""));
        assertTrue(back.contains("\"cost\":0"));
    }
}
