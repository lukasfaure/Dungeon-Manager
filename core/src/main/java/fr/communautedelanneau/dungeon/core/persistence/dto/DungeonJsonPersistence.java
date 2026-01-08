package fr.communautedelanneau.dungeon.core.persistence.dto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;

public class DungeonJsonPersistence {

    private static final Path SAVE_DIR = Path.of("core", "saves");

    private final ObjectMapper mapper;
    private final DungeonMapper dungeonMapper;

    public DungeonJsonPersistence() {
        this.mapper = new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT);
        this.dungeonMapper = new DungeonMapper();
    }

    public void save(DungeonEditorService dungeon, String saveName) throws IOException {
        Files.createDirectories(SAVE_DIR);

        Path file = SAVE_DIR.resolve(saveName + ".json");
        EditorSaveDto dto = dungeonMapper.editorToDto(dungeon);
        mapper.writeValue(file.toFile(), dto);
    }

    public DungeonEditorService load(String saveName) throws IOException {
        Path file = SAVE_DIR.resolve(saveName + ".json");
        EditorSaveDto dto = mapper.readValue(file.toFile(), EditorSaveDto.class);
        return dungeonMapper.dtoToEditorService(dto);
    }

    public boolean exists(String saveName) {
    Path file = SAVE_DIR.resolve(saveName + ".json");
    
    return Files.exists(file);
}

    public boolean deleteSave(String saveName) throws IOException {
        Path file = SAVE_DIR.resolve(saveName + ".json");
        
        return Files.deleteIfExists(file);
    }
}
