package fr.communautedelanneau.dungeon.core.persistence;

import java.io.IOException;

import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;

public interface GamePersistence {
    void save(DungeonEditorService editor, String saveName) throws IOException;

    DungeonEditorService load(String saveName) throws IOException;

    boolean exists(String saveName);

    boolean deleteSave(String saveName) throws IOException;
}
