package fr.communautedelanneau.dungeon.core.app;

import java.io.IOException;

import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.edit.WaveEditorService;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.persistence.dto.DungeonJsonPersistence;
import fr.communautedelanneau.dungeon.core.utils.Ansi;

public final class GameFacade {

    private static GameFacade instance;
    private static final double SCORE_BONUS_MULTIPLIER = 0.1;
    private Dungeon dungeon;
    private DungeonEditorService editor;
    private WaveEditorService waveEditor;
    private final DungeonJsonPersistence persistence = new DungeonJsonPersistence();



    private GameFacade() {
        this.dungeon = Dungeon.createDefault();
        this.editor = new DungeonEditorService(dungeon, new BudgetManager(600));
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
        phase = GamePhase.EDITING;
    }
    private GamePhase phase = GamePhase.EDITING;

    public GamePhase phase() { return phase; }

    public boolean canEdit() {
        return phase == GamePhase.EDITING;
    }

    public EditResult place(String tileId, Position pos) {
        if (!canEdit()) {
            return new EditResult(Ansi.RED+"Impossible de modifier le donjon pendant une vague."+Ansi.RESET, false);
        }
        return editor.place(tileId, pos);
    }

    public EditResult upgradeSize() {
    if (!canEdit()) {
        return new EditResult(Ansi.RED+"Impossible d'agrandir le donjon pendant une vague."+Ansi.RESET, false);
    }
    return editor.upgradeSize();
    }

    public EditResult downgradeSize() {
    if (!canEdit()) {
        return new EditResult(Ansi.RED+"Impossible de réduire le donjon pendant une vague."+Ansi.RESET, false);
    }
    return editor.downgradeSize();
    }

    public EditResult remove(Position pos) {
        if (!canEdit()) {
            return new EditResult(Ansi.RED+"Impossible de modifier le donjon pendant une vague."+Ansi.RESET, false);
        }
        return editor.remove(pos);
    }

    public EditResult addMonster(Position pos, String type) {
        if (!canEdit()) {
            return new EditResult(Ansi.RED+"Impossible de modifier le donjon pendant une vague."+Ansi.RESET, false);
        }
        return editor.placeMonster(pos, type);
    }
    public EditResult startWave() {
        if (!canEdit()) return new EditResult(Ansi.RED+"Une vague est déjà en cours."+Ansi.RESET, false);

        boolean started = waveEditor.tryStartNewWave();
        if (!started) {
            return new EditResult(Ansi.RED+"Impossible de lancer la vague : trésor inaccessible ou vague invalide."+Ansi.RESET, false);
        }

        phase = GamePhase.WAVE_RUNNING;
        return new EditResult(Ansi.GOLD+"Vague lancée."+Ansi.RESET, true);
    }

    public EditResult setHeroStrategy(String name) {
        if (!canEdit()) {
            return new EditResult(Ansi.RED+"Impossible de changer la stratégie pendant une vague."+Ansi.RESET, false);
        }
        return waveEditor.setStrategy(name);
    }



    public void nextTurn() {
        if (phase != GamePhase.WAVE_RUNNING) return;
        boolean wasRunning = waveEditor.isWaveRunning();
        waveEditor.playNextTurn();
        waveEditor.checkAndProgress();
        boolean runningNow = waveEditor.isWaveRunning();

        // Si la vague est finie -> retour en édition
        if (wasRunning && !runningNow) {
            var summary = waveEditor.getScoreHistory().getLastSummary();
            if (summary != null) {
                int score = summary.score();
                int bonus = (int)Math.round(Math.max(0, score) * SCORE_BONUS_MULTIPLIER);
                if (bonus > 0) {
                    editor.budgetManager().refund(bonus);
                }
            }
            phase = GamePhase.EDITING;
        }
    }

    public EditResult abortWave() {
        if (phase != GamePhase.WAVE_RUNNING) {
            return new EditResult(Ansi.RED+"Aucune vague en cours."+Ansi.RESET, false);
        }
        waveEditor.abortWave();
        phase = GamePhase.EDITING;
        return new EditResult(Ansi.RED+"Vague abandonnée."+Ansi.RESET, true);
    }
    // Visible pour les tests

    static void resetInstanceForTests() {
        instance = null;
    }

    public void saveGame(String saveName) {
        if (editor == null) {
            System.out.println(Ansi.RED+"Aucune partie en cours à sauvegarder."+Ansi.RESET);
            return;
        }

        if (saveName.endsWith(".json")) {
            saveName = saveName.substring(0, saveName.length() - 5);
        }

        if (persistence.exists(saveName)) {
            System.err.println(Ansi.RED+"Le nom '" + saveName + "' est déjà pris !"+Ansi.RESET);
            System.err.println(Ansi.RED+"Utilisez un autre nom ou supprimez l'ancien fichier."+Ansi.RESET);
            return;
        }
        
        try {
            persistence.save(editor, saveName);
            System.out.println("✅ Partie sauvegardée : " + saveName);
        } catch (IOException e) {
            System.err.println(Ansi.RED+"Erreur technique : " + e.getMessage()+Ansi.RESET);
        }
    }



    public void loadGame(String saveName) {
        if (saveName.endsWith(".json")) {
            saveName = saveName.substring(0, saveName.length() - 5);
        }

        if (!persistence.exists(saveName)) {
            System.err.println(Ansi.RED+"Erreur : La sauvegarde '" + saveName + "' n'existe pas."+Ansi.RESET);
            return;
        }

        try {
            this.editor = persistence.load(saveName);
            this.dungeon = editor.dungeon();
            this.waveEditor = new WaveEditorService(this.dungeon);
            this.phase = GamePhase.EDITING;
            System.out.println("✅ Partie chargée : " + saveName);
        } catch (IOException e) {
            System.err.println(Ansi.RED+"Erreur de lecture : " + e.getMessage()+Ansi.RESET);
        }
    }

    public void deleteGame(String saveName) {
        if (saveName.endsWith(".json")) {
            saveName = saveName.substring(0, saveName.length() - 5);
        }

        try {
            boolean deleted = persistence.deleteSave(saveName);
            
            if (deleted) {
                System.out.println(Ansi.GREEN+"Sauvegarde '" + saveName + "' supprimée avec succès."+Ansi.RESET);
            } else {
                System.out.println(Ansi.RED+"Impossible de supprimer : le fichier '" + saveName + "' n'existe pas."+Ansi.RESET);
            }
            
        } catch (IOException e) {
            System.err.println(Ansi.RED+"Erreur technique lors de la suppression : " + e.getMessage()+Ansi.RESET);
        }
    }
}
