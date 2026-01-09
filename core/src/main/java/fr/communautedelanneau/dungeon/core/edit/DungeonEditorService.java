package fr.communautedelanneau.dungeon.core.edit;

import fr.communautedelanneau.dungeon.core.factory.monster.DefaultMonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterRegistry;
import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileRegistry;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.strategy.DefaultExpansionStrategy;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TileType;

public class DungeonEditorService {

    private final Dungeon dungeon;
    private BudgetManager budgetManager;
    private final int initialBudget;
    private final int initialSize;
    private final TileCreator tileCreator;
    private final TileRegistry tileRegistry;
    private final MonsterRegistry monsterRegistry;
    private final GridResizer gridResizer;

    private int totalExpansionCost = 0; // cout de resize

    public DungeonEditorService(Dungeon dungeon, BudgetManager budgetManager) {
        this(dungeon, budgetManager, new DefaultTileCreator(), new DefaultMonsterCreator());
    }

    public DungeonEditorService(Dungeon dungeon, BudgetManager budgetManager, TileCreator tileCreator, MonsterCreator monsterCreator) {
        this.dungeon = dungeon;
        this.budgetManager = budgetManager;
        this.initialBudget = budgetManager.remaining();
        this.initialSize = dungeon.grid().width();
        this.tileCreator = tileCreator;
        this.tileRegistry = new TileRegistry(tileCreator);
        this.monsterRegistry = new MonsterRegistry(monsterCreator);
        this.gridResizer = new GridResizer(new DefaultExpansionStrategy());
    }

    public BudgetManager budgetManager() {
        return this.budgetManager;
    }

    public int constructionCost() {
        return Math.max(0, initialBudget - budgetManager.remaining());
    }

    public Dungeon dungeon() {
        return this.dungeon;
    }

    public void resetDungeon() {
        int width = this.dungeon.grid().width();
        int height = this.dungeon.grid().height();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = this.dungeon.grid().cellAt(new Position(x, y));
                cell.setTile(tileCreator.createFloor());
                cell.setOccupant(null);
                cell.clearMonsters();
            }
        }

        if (width > 0 && height > 0) {
            Position entryPos = new Position(0, 0);
            Position treasurePos = new Position(width - 1, height - 1);
            this.dungeon.setEntry(entryPos);
            this.dungeon.setTreasure(treasurePos);
            this.dungeon.grid().cellAt(entryPos).setTile(tileCreator.createEntry());
            this.dungeon.grid().cellAt(treasurePos).setTile(tileCreator.createTreasure());
        }

        this.budgetManager = new BudgetManager(initialBudget - totalExpansionCost);
    }

    public void resetAll() {
        totalExpansionCost = 0;
        resizeGrid(initialSize);
    }

    public EditResult upgradeSize() { //+2x2 -cout
        int cost = gridResizer.getExpansionCost();
        if (!budgetManager.canSpend(cost)) {
            return new EditResult(Ansi.RED+"Pas assez de budget pour agrandir !"+Ansi.RESET, false);
        }

        int newSize = gridResizer.getExpandedSize(dungeon.grid().width());

        this.totalExpansionCost += cost;
        resizeGrid(newSize);
        
        return new EditResult("Agrandissement en " + newSize + "x" + newSize, true);
    }

    public EditResult downgradeSize() { //-2x2 + remboursement
        if (dungeon.grid().width() <= 4) return new EditResult("Taille minimale atteinte", false);
        int cost = gridResizer.getExpansionCost();
        this.totalExpansionCost -= cost;
        
        int newSize = gridResizer.getReducedSize(dungeon.grid().width());
        resizeGrid(newSize);
        // on considère qu'on récupère le coût d'expansion précédent
        this.budgetManager.refund(cost);
        return new EditResult("Réduction en " + newSize + "x" + newSize + " (remboursement de " + cost + ")", true);
    }

    private void resizeGrid(int size) {
        gridResizer.resize(dungeon, size);
        resetDungeon();
    }

    public EditResult place(String tileId, Position pos) {

        // Vérifier si la position est valide
        int height = this.dungeon.grid().height();
        int width = this.dungeon.grid().width();
        int x = pos.x();
        int y = pos.y();

        if (x < height && y < width && x >= 0 && y >= 0) {

        }
        else {
            return new EditResult(Ansi.RED+"Position invalide : (" + x + "," + y + ") est hors de la grille " + width + "x" + height+Ansi.RESET, false);
        }

        // Création des tuiles et ajout dans dungeon
        Cell cell = this.dungeon.grid().cellAt(pos);
        Monster monster = cell.getMonsters();
        Tile tile = cell.getTile();
        TileType tileType = TileType.fromTile(tile);

        // Si la case est déjà autre chose que le sol, alors on peut pas mettre 2 choses
        if (tileType != TileType.FLOOR) {
            return new EditResult("Déjà un objet sur la case : (" + x + "," + y + ") :( , veuillez le remove avant d'en placer un autre !", false);
        }

        // Déjà un monstre sur la case = on peut pas poser autre chose
        if(monster != null) {
            return new EditResult(Ansi.RED+"Déjà un monstre sur la case : (" + x + "," + y + ") :( , veuillez le remove avant de placer autre chose !"+Ansi.RESET, false);

        }

        String normalized = TileRegistry.normalizeKey(tileId);
        Tile newTile;
        try {
            newTile = tileRegistry.create(tileId);
        } catch (IllegalArgumentException e) {
            return new EditResult(e.getMessage(), false);
        }
        int cost = newTile.cost();

        // On met à jour le buget
        if (!this.budgetManager.canSpend(cost)) {
            return new EditResult("Pas assez de budget ! (Coût: " + cost + ", Reste: " + budgetManager.remaining() + ")", false);
        }
        this.budgetManager.spend(cost);

        if ("entry".equals(normalized)) {
            dungeon.placeEntry(cell.getPosition(), tileCreator);
        } else if ("treasure".equals(normalized)) {
            dungeon.placeTreasure(cell.getPosition(), tileCreator);
        } else {
            cell.setTile(newTile);
        }

        // On retourne le succès

        return new EditResult("Succès : " + normalized + " placé. (Reste : " + this.budgetManager.remaining() + ")", true);
    }


    public EditResult remove(Position pos) {

        // 2. Vérifier si la position est valide
        int height = this.dungeon.grid().height();
        int width = this.dungeon.grid().width();
        int x = pos.x();
        int y = pos.y();

        if (x < height && y < width && x >= 0 && y >= 0) {

        }
        else {
            return new EditResult(Ansi.RED+"Position invalide : (" + x + "," + y + ") est hors de la grille " + width + "x" + height+Ansi.RESET, false);
        }

        // 3. Création des tuiles et ajout dans dungeon
        int cost = 0;
        Cell cell = this.dungeon.grid().cellAt(pos);
        Tile tile = cell.getTile();
        Monster monsters = cell.getMonsters();
        Tile floor = tileCreator.createFloor();
        TileType tileType = TileType.fromTile(tile);

        if (!tileType.isRemovable()) {
            if (tileType == TileType.ENTRY) {
                return new EditResult("Impossible de supprimer l'entrée ! Cependant vous pouvez la déplacer via le mot-clé \"place entry x y\"", false);
            }
            if (tileType == TileType.TREASURE) {
                return new EditResult("Impossible de supprimer le trésor ! Cependant vous pouvez la déplacer via le mot-clé \"place treasure x y\"", false);
            }
        }

        if (tileType != TileType.FLOOR) {
            cost = tile.cost();
            cell.setTile(floor);
        }

        // La liste est vide, aucun monstre n'est présent
        if (monsters != null) {
            Monster monster = monsters;
            cell.removeMonster(monster);
            cost = monster.getCost();
        }

        // 4. On met à jour le budget
        this.budgetManager.refund(cost);

        // 5. On retourne le succès
        return new EditResult("Succès : " + tile.type() + " retiré. (Reste : " + this.budgetManager.remaining() + ")", true);
    }

    public EditResult placeMonster(Position pos, String monsterType) {
        
        // 1. Vérifier si la position est valide
        int height = this.dungeon.grid().height();
        int width = this.dungeon.grid().width();
        int x = pos.x();
        int y = pos.y();

        if (x < height && y < width && x >= 0 && y >= 0) {

        }
        else {
            return new EditResult(Ansi.RED+"Position invalide : (" + x + "," + y + ") est hors de la grille " + width + "x" + height+Ansi.RESET, false);
        }

        Cell cell = this.dungeon.grid().cellAt(pos);
        Monster monster = cell.getMonsters();
        Tile tile = cell.getTile();
        TileType tileType = TileType.fromTile(tile);

        if (tileType != TileType.FLOOR) {
            return new EditResult("Déjà un objet sur la case : (" + x + "," + y + ") :( , veuillez le remove avant de placer un" + tile.type() + " !", false);
        }


        if(monster != null) {
            return new EditResult(Ansi.RED+"Déjà un monstre sur la case : (" + x + "," + y + ") :( , veuillez remove le " + monster.type() + "avant de poser un " + monsterType + "!"+Ansi.RESET, false);
        }
        Monster new_monster;
        try {
            new_monster = monsterRegistry.create(monsterType);
        } catch (IllegalArgumentException e) {
            return new EditResult(e.getMessage(), false);
        }

        int cost = new_monster.getCost();

        // Vérification du budget
        if (!this.budgetManager.canSpend(cost)) {
            return new EditResult(Ansi.RED+"Pas assez de budget ! (Coût: " + cost + ", Reste: " + budgetManager.remaining() + ")"+Ansi.RESET, false);
        }
        
        // Monstre accepté !
        cell.addMonster(new_monster);

        // 4. On met à jour le buget
        this.budgetManager.spend(cost);
        
        return new EditResult(Ansi.GREEN+"Succès : " + new_monster.type() + " placé. (Reste : " + this.budgetManager.remaining() + ")"+Ansi.RESET, true);

    }



 
}
