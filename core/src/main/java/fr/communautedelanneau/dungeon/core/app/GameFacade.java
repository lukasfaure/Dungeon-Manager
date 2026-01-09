package fr.communautedelanneau.dungeon.core.app;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import fr.communautedelanneau.dungeon.core.ai.BfsStrategy;
import fr.communautedelanneau.dungeon.core.ai.HeroAiService;
import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.core.edit.WaveEditorService;
import fr.communautedelanneau.dungeon.core.factory.hero.AragornCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.GandalfCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.GimliCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.HeroCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.DefaultMonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.CombatManager;
import fr.communautedelanneau.dungeon.core.model.manager.MoveManager;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.factory.FactoryRegistry;
import fr.communautedelanneau.dungeon.core.persistence.GamePersistence;
import fr.communautedelanneau.dungeon.core.persistence.dto.DungeonMapper;
import fr.communautedelanneau.dungeon.core.persistence.dto.DungeonJsonPersistence;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;

public final class GameFacade {

    private Dungeon dungeon;
    private DungeonEditorService editor;
    private WaveEditorService waveEditor;
    private final GamePersistence persistence;
    private final GameState gameState;
    private final BudgetBonusCalculator bonusCalculator;
    private final FactoryRegistry factoryRegistry;

    public GameFacade() {
        this(defaultComponents());
    }

    private GameFacade(DefaultComponents components) {
        this(Dungeon.createDefault(), new BudgetManager(600), components.persistence(),
             new GameState(), new BudgetBonusCalculator(), components.factoryRegistry());
    }

    private static DefaultComponents defaultComponents() {
        FactoryRegistry registry = new FactoryRegistry();
        GamePersistence persistence = new DungeonJsonPersistence(
            new DungeonMapper(registry.getTileCreator(), registry.getMonsterCreator()));
        return new DefaultComponents(registry, persistence);
    }

    public GameFacade(Dungeon dungeon, BudgetManager budgetManager, GamePersistence persistence,
                      GameState gameState, BudgetBonusCalculator bonusCalculator,
                      FactoryRegistry factoryRegistry) {
        this.dungeon = dungeon;
        this.editor = new DungeonEditorService(
            dungeon, budgetManager, 
            factoryRegistry.getTileCreator(), 
            factoryRegistry.getMonsterCreator());
        this.waveEditor = createWaveEditor(dungeon, factoryRegistry);
        this.persistence = persistence;
        this.gameState = gameState;
        this.bonusCalculator = bonusCalculator;
        this.factoryRegistry = factoryRegistry;
    }

    private record DefaultComponents(FactoryRegistry factoryRegistry, GamePersistence persistence) {}

    private static WaveEditorService createWaveEditor(Dungeon dungeon, FactoryRegistry factoryRegistry) {
        CombatManager combatManager = new CombatManager(dungeon);
        MoveManager moveManager = new MoveManager(dungeon, factoryRegistry.getTileCreator());
        HeroAiService aiService = new HeroAiService(dungeon, moveManager, new BfsStrategy());
        return new WaveEditorService(dungeon, combatManager, moveManager, aiService,
            factoryRegistry.getAragornCreator(), 
            factoryRegistry.getGimliCreator(), 
            factoryRegistry.getGandalfCreator());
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

    public void addObserver(GameObserver observer) {
        gameState.addObserver(observer);
    }

    public void removeObserver(GameObserver observer) {
        gameState.removeObserver(observer);
    }

    private void notifyWaveStarted() {
        gameState.notifyWaveStarted();
    }

    private void notifyWaveEnded(WaveSummary summary) {
        gameState.notifyWaveEnded(summary);
    }

    private void notifyTurnPlayed() {
        gameState.notifyTurnPlayed();
    }

    private void notifyGameStateChanged() {
        gameState.notifyGameStateChanged();
    }

    public void reset() {
        editor.resetDungeon();
        waveEditor.reset();
        gameState.setPhase(GamePhase.EDITING);
        notifyGameStateChanged();
    }

    public GamePhase phase() { 
        return gameState.getPhase(); 
    }

    public boolean canEdit() {
        return gameState.canEdit();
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

        gameState.setPhase(GamePhase.WAVE_RUNNING);
        notifyWaveStarted();
        notifyGameStateChanged();
        return new EditResult("Vague lancée.", true);
    }

    public EditResult setHeroStrategy(String name) {
        if (!canEdit()) {
            return new EditResult(Ansi.RED+"Impossible de changer la stratégie pendant une vague."+Ansi.RESET, false);
        }
        return waveEditor.setStrategy(name);
    }



    public void nextTurn() {
        if (gameState.getPhase() != GamePhase.WAVE_RUNNING) return;
        waveEditor.playNextTurn();
        notifyTurnPlayed();
        var summary = waveEditor.checkAndProgress(editor.constructionCost());
        if (summary == null) {
            return;
        }

        int bonus = bonusCalculator.calculateBonus(summary);
        if (bonus > 0) {
            editor.budgetManager().refund(bonus);
        }
        gameState.setPhase(GamePhase.EDITING);
        notifyWaveEnded(summary);
        notifyGameStateChanged();
    }

    public EditResult abortWave() {
        if (gameState.getPhase() != GamePhase.WAVE_RUNNING) {
            return new EditResult("Aucune vague en cours.", false);
        }
        waveEditor.abortWave();
        gameState.setPhase(GamePhase.EDITING);
        notifyGameStateChanged();
        return new EditResult("Vague abandonnée.", true);
    }
    public EditResult saveGame(String saveName) {
        if (editor == null) {
            return new EditResult("Aucune partie en cours à sauvegarder.", false);
        }

        if (saveName.endsWith(".json")) {
            saveName = saveName.substring(0, saveName.length() - 5);
        }

        if (persistence.exists(saveName)) {
            return new EditResult("Le nom '" + saveName + "' est déjà pris. Utilisez un autre nom ou supprimez l'ancien fichier.", false);
        }

        try {
            persistence.save(editor, saveName);
            return new EditResult("Partie sauvegardée : " + saveName, true);
        } catch (IOException e) {
            return new EditResult("Erreur technique lors de la sauvegarde : " + e.getMessage(), false);
        }
    }



    public EditResult loadGame(String saveName) {
        if (saveName.endsWith(".json")) {
            saveName = saveName.substring(0, saveName.length() - 5);
        }

        if (!persistence.exists(saveName)) {
            return new EditResult("La sauvegarde '" + saveName + "' n'existe pas.", false);
        }

        try {
            this.editor = persistence.load(saveName);
            this.dungeon = editor.dungeon();
            this.waveEditor = createWaveEditor(this.dungeon, factoryRegistry);
            this.gameState.setPhase(GamePhase.EDITING);
            notifyGameStateChanged();
            return new EditResult("Sauvegarde chargée : " + saveName, true);
        } catch (IOException e) {
            return new EditResult("Erreur de lecture de la sauvegarde : " + e.getMessage(), false);
        }
    }

    public EditResult deleteGame(String saveName) {
        if (saveName.endsWith(".json")) {
            saveName = saveName.substring(0, saveName.length() - 5);
        }

        try {
            boolean deleted = persistence.deleteSave(saveName);
            if (deleted) {
                return new EditResult("Sauvegarde '" + saveName + "' supprimée avec succès.", true);
            } else {
                return new EditResult("Impossible de supprimer : le fichier '" + saveName + "' n'existe pas.", false);
            }
        } catch (IOException e) {
            return new EditResult("Erreur technique lors de la suppression : " + e.getMessage(), false);
        }
    }
}
