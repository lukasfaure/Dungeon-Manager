package fr.communautedelanneau.dungeon.core.edit;

import fr.communautedelanneau.dungeon.core.factory.monster.DefaultMonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.strategy.DefaultExpansionStrategy;
import fr.communautedelanneau.dungeon.core.model.strategy.ExpansionStrategy;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;
import fr.communautedelanneau.dungeon.core.utils.Ansi;

public class DungeonEditorService {

    private final Dungeon dungeon;
    private BudgetManager budgetManager;
    private final int initialBudget;
    private final int initialSize;

    private int totalExpansionCost = 0; // cout de resize
    private final ExpansionStrategy expansionStrategy = new DefaultExpansionStrategy();

    public DungeonEditorService(Dungeon dungeon, BudgetManager budgetManager) {
        this.dungeon = dungeon;
        this.budgetManager = budgetManager;
        this.initialBudget = budgetManager.remaining();
        this.initialSize = dungeon.grid().width();
    }

    public BudgetManager budgetManager() {
        return this.budgetManager;
    }

    public Dungeon dungeon() {
        return this.dungeon;
    }

    public void resetDungeon() {
        int width = this.dungeon.grid().width();
        int height = this.dungeon.grid().height();

        var creator = new DefaultTileCreator();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = this.dungeon.grid().cellAt(new Position(x, y));
                cell.setTile(creator.createFloor());
                cell.setOccupant(null);
                cell.clearMonsters();
            }
        }

        if (width > 0 && height > 0) {
            Position entryPos = new Position(0, 0);
            Position treasurePos = new Position(width - 1, height - 1);
            this.dungeon.setEntry(entryPos);
            this.dungeon.setTreasure(treasurePos);
            this.dungeon.grid().cellAt(entryPos).setTile(creator.createEntry());
            this.dungeon.grid().cellAt(treasurePos).setTile(creator.createTreasure());
        }

        this.budgetManager = new BudgetManager(initialBudget - totalExpansionCost);
    }

    public void resetAll() {
        totalExpansionCost = 0;
        resizeGrid(initialSize);
    }

    public EditResult upgradeSize() { //+2x2 -cout
        int cost = expansionStrategy.getCost();
        if (!budgetManager.canSpend(cost)) {
            return new EditResult(Ansi.RED+"Pas assez de budget pour agrandir !"+Ansi.RESET, false);
        }

        int newSize = expansionStrategy.getSize(dungeon.grid().width());

        this.totalExpansionCost += cost;
        resizeGrid(newSize);
        
        return new EditResult("Agrandissement en " + newSize + "x" + newSize, true);
    }

    public EditResult downgradeSize() { //-2x2 + remboursement
        if (dungeon.grid().width() <= 4) return new EditResult(Ansi.RED+"Taille minimale atteinte"+Ansi.RESET, false);
        int cost = expansionStrategy.getCost();
        this.totalExpansionCost -= cost;
        
        int newSize = expansionStrategy.getReducedSize(dungeon.grid().width());
        resizeGrid(newSize);
        return new EditResult(Ansi.GREEN+"Réduction en " + newSize + "x" + newSize + " (10 remboursés)"+Ansi.RESET, true);
    }

    private void resizeGrid(int size) {
        Grid newGrid = new Grid(size, size);
        this.dungeon.updateGrid(newGrid);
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
        //System.out.println("DEBUG DungeonEditor ligne 40 : tileid : ");
        Cell cell = this.dungeon.grid().cellAt(pos);
        Monster monster = cell.getMonsters();
        Tile tile = cell.getTile();

        // Si la case est déjà autre chose que le sol, alors on peut pas mettre 2 choses
        if(!tile.type().equals("FloorTile")) {
            return new EditResult(Ansi.RED+"Déjà un objet sur la case : (" + x + "," + y + ") :( , veuillez le remove avant d'en placer un autre !"+Ansi.RESET, false);
        }

        // Déjà un monstre sur la case = on peut pas poser autre chose
        if(monster != null) {
            return new EditResult(Ansi.RED+"Déjà un monstre sur la case : (" + x + "," + y + ") :( , veuillez le remove avant de placer autre chose !"+Ansi.RESET, false);

        }

        Tile newTile = switch (tileId) {
            case "floor" -> new FloorTile();
            case "trap" -> new TrapTile();
            case "wall" -> new WallTile();
            // Assure-toi que ces classes sont bien importées ou utilise ta TileCreator
            case "entry" -> new EntryTile();
            case "treasure" -> new TreasureTile();
            default -> null;
        };

    // Gestion d'erreur si le type n'existe pas
    if (newTile == null) {
        return new EditResult(Ansi.RED+"Type de tuile inconnu : " + tileId+Ansi.RESET, false);
    }
    int cost = newTile.cost();

    // On met à jour le buget
    if (!this.budgetManager.canSpend(cost)) {
        return new EditResult(Ansi.RED+"Pas assez de budget ! (Coût: " + cost + ", Reste: " + budgetManager.remaining() + ")"+Ansi.RESET, false);
    }
    this.budgetManager.spend(cost);

    if (tileId.equals("entry")) {
        remove_entry(); // Retire l'ancienne
        place_new_entry(cell); // Met à jour la coordonnée dans Dungeon
    } else if (tileId.equals("treasure")) {
        remove_treasure(); // Retire l'ancien
        place_new_treasure(cell); // Met à jour la coordonnée dans Dungeon
    } else {
        cell.setTile(newTile);
    }

    // On retourne le succès

    return new EditResult(Ansi.GREEN+"Succès : " + tileId + " placé. (Reste : " + this.budgetManager.remaining() + ")"+Ansi.RESET, true);
    }

    // Retire l'ancienne entry
    private void remove_entry() {

        // On récupere sa case pour la retirer
        Position position_old_entry = dungeon.entry();
        Cell old_cell = dungeon.grid().cellAt(position_old_entry);
        TileCreator creator = new DefaultTileCreator();
        Tile floor = creator.createFloor();

        // Remplacement par une case floor
        old_cell.setTile(floor);

    }

    public void place_new_entry(Cell new_cell) {
        TileCreator creator = new DefaultTileCreator(); 
        Tile entry = creator.createEntry();

        new_cell.setTile(entry);
        dungeon.setEntry(new_cell.getPosition());
    }

    // Retire l'ancienne entry
    private void remove_treasure() {

        // On récupere sa case pour la retirer
        Position position_old_treasure = dungeon.treasure();
        Cell old_cell = dungeon.grid().cellAt(position_old_treasure);
        TileCreator creator = new DefaultTileCreator();
        Tile floor = creator.createFloor();

        // Remplacement par une case floor
        old_cell.setTile(floor);

    }

    public void place_new_treasure(Cell new_cell) {
        TileCreator creator = new DefaultTileCreator(); 
        Tile treasure = creator.createTreasure();

        new_cell.setTile(treasure);
        dungeon.setTreasure(new_cell.getPosition());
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
        FloorTile floor = new FloorTile();

        switch (tile.type()) {
            case "FloorTile" -> {
                cost = tile.cost();
                cell.setTile(floor);

                //System.out.println("DEBUG DungeonEditor ligne 76 : " + floor.type());
            }

            case "TrapTile" -> {
                cost = tile.cost();
                cell.setTile(floor);

                //System.out.println("DEBUG DungeonEditor ligne 76 : " + tile.type());
            }

            case "WallTile" -> {
                cost = tile.cost();
                cell.setTile(floor);

                //System.out.println("DEBUG DungeonEditor ligne 76 : " + wall.type());
            }

            case "EntryTile" -> {
                return new EditResult(Ansi.RED+"Impossible de supprimer l'entrée ! Cependant vous pouvez la déplacer via le mot-clé \"place entry x y\""+Ansi.RESET, false);
            }

            case "TreasureTile" -> {
                return new EditResult(Ansi.RED+"Impossible de supprimer le trésor ! Cependant vous pouvez la déplacer via le mot-clé \"place treasure x y\""+Ansi.RESET, false);
            }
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
    return new EditResult(Ansi.GREEN+"Succès : " + tile.type() + " retiré. (Reste : " + this.budgetManager.remaining() + ")"+Ansi.RESET, true);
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

        if(!tile.type().equals("FloorTile")) {
            return new EditResult(Ansi.RED+"Déjà un objet sur la case : (" + x + "," + y + ") :( , veuillez le remove avant de placer un" + tile.type() + " !"+Ansi.RESET, false);
        }


        MonsterCreator creator = new DefaultMonsterCreator();

      
        if(monster != null) {
            return new EditResult(Ansi.RED+"Déjà un monstre sur la case : (" + x + "," + y + ") :( , veuillez remove le " + monster.type() + "avant de poser un " + monsterType + "!"+Ansi.RESET, false);
        }
        Monster new_monster = switch (monsterType) {
            case "goblin" -> creator.createGoblin();
            case "nazgul" -> creator.createNazgul();
            case "urukhai" -> creator.createUrukhai();
            default -> null;
        };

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
