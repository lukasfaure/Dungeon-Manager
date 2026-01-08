    package fr.communautedelanneau.dungeon.core.app;

    import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;
    import fr.communautedelanneau.dungeon.core.edit.EditResult;
    import fr.communautedelanneau.dungeon.core.edit.WaveEditorService;
    import fr.communautedelanneau.dungeon.core.model.Dungeon;
    import fr.communautedelanneau.dungeon.core.model.Position;
    import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;

    public final class GameFacade {

        private static GameFacade instance;

        private Dungeon dungeon;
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
            phase = GamePhase.EDITING;
        }
        private GamePhase phase = GamePhase.EDITING;

        public GamePhase phase() { return phase; }

        public boolean canEdit() {
            return phase == GamePhase.EDITING;
        }

        public EditResult place(String tileId, Position pos) {
            if (!canEdit()) {
                return new EditResult("Impossible de modifier le donjon pendant une vague.", false);
            }
            return editor.place(tileId, pos);
        }

        public EditResult upgradeSize() {
        if (!canEdit()) {
            return new EditResult("Impossible d'agrandir le donjon pendant une vague.", false);
        }
        return editor.upgradeSize();
        }

        public EditResult downgradeSize() {
        if (!canEdit()) {
            return new EditResult("Impossible de réduire le donjon pendant une vague.", false);
        }
        return editor.downgradeSize();
        }

        public EditResult remove(Position pos) {
            if (!canEdit()) {
                return new EditResult("Impossible de modifier le donjon pendant une vague.", false);
            }
            return editor.remove(pos);
        }

        public EditResult addMonster(Position pos, String type) {
            if (!canEdit()) {
                return new EditResult("Impossible de modifier le donjon pendant une vague.", false);
            }
            return editor.placeMonster(pos, type);
        }
        public EditResult startWave() {
            if (!canEdit()) return new EditResult("Une vague est déjà en cours.", false);

            boolean started = waveEditor.tryStartNewWave();
            if (!started) {
                return new EditResult("Impossible de lancer la vague : trésor inaccessible ou vague invalide.", false);
            }

            phase = GamePhase.WAVE_RUNNING;
            return new EditResult("Vague lancée.", true);
        }

        public void nextTurn() {
            if (phase != GamePhase.WAVE_RUNNING) return;

            waveEditor.playNextTurn();
            waveEditor.checkAndProgress();

            // Si la vague est finie -> retour en édition
            if (!waveEditor.isWaveRunning()) {
                phase = GamePhase.EDITING;
            }
        }
        // Visible pour les tests
        static void resetInstanceForTests() {
            instance = null;
        }

    }

