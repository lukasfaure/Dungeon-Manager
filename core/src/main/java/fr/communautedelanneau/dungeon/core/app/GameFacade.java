package fr.communautedelanneau.dungeon.core.app;

import java.io.IOException;

import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;
import fr.communautedelanneau.dungeon.core.edit.WaveEditorService;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.persistence.dto.DungeonJsonPersistence;

public final class GameFacade {

    private static GameFacade instance;

    private Dungeon dungeon;
    private DungeonEditorService editor;
    private final WaveEditorService waveEditor;
    private final DungeonJsonPersistence persistence = new DungeonJsonPersistence();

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

    public void saveGame(String saveName) {
        if (editor == null) {
            System.out.println("❌ Aucune partie en cours à sauvegarder.");
            return;
        }

        if (saveName.endsWith(".json")) {
            saveName = saveName.substring(0, saveName.length() - 5);
        }

        if (persistence.exists(saveName)) {
            System.err.println("⚠️ Le nom '" + saveName + "' est déjà pris !");
            System.err.println("Utilisez un autre nom ou supprimez l'ancien fichier.");
            return;
        }
        
        try {
            persistence.save(editor, saveName);
            System.out.println("✅ Partie sauvegardée : " + saveName);
        } catch (IOException e) {
            System.err.println("❌ Erreur technique : " + e.getMessage());
        }
    }



    public void loadGame(String saveName) {
        if (saveName.endsWith(".json")) {
            saveName = saveName.substring(0, saveName.length() - 5);
        }

        if (!persistence.exists(saveName)) {
            System.err.println("❌ Erreur : La sauvegarde '" + saveName + "' n'existe pas.");
            return;
        }

        try {
            this.editor = persistence.load(saveName);
            this.dungeon = editor.dungeon();
            System.out.println("✅ Partie chargée : " + saveName);
        } catch (IOException e) {
            System.err.println("❌ Erreur de lecture : " + e.getMessage());
        }
    }

    public void deleteGame(String saveName) {
    if (saveName.endsWith(".json")) {
        saveName = saveName.substring(0, saveName.length() - 5);
    }

    try {
        boolean deleted = persistence.deleteSave(saveName);
        
        if (deleted) {
            System.out.println("🗑️ Sauvegarde '" + saveName + "' supprimée avec succès.");
        } else {
            System.out.println("⚠️ Impossible de supprimer : le fichier '" + saveName + "' n'existe pas.");
        }
        
    } catch (IOException e) {
        System.err.println("❌ Erreur technique lors de la suppression : " + e.getMessage());
    }
}
}
