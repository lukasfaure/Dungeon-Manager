package fr.communautedelanneau.dungeon.core.app;

import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;
import fr.communautedelanneau.dungeon.core.edit.WaveEditorService;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;

public final class GameFacade {

    private static GameFacade instance;

    private final Dungeon dungeon;
    private final DungeonEditorService editor;
    private final WaveEditorService waveEditor;

    private GameFacade() {
        this.dungeon = Dungeon.createDefault();
        this.editor = new DungeonEditorService(dungeon, new BudgetManager(1000));
        this.waveEditor = new WaveEditorService(dungeon);
    }

    public static GameFacade getInstance() {
        if (instance == null) {
            instance = new GameFacade();
        }
        return instance;
    }

    public Dungeon dungeon() {
        return dungeon;
    }

    public DungeonEditorService editor() {
        return editor;
    }

    public WaveEditorService waveEditor() {
        return waveEditor;
    }

    public void reset() {
        editor.resetDungeon();
        waveEditor.reset();
    }
}
