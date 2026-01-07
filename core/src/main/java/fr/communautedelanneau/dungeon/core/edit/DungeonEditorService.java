package fr.communautedelanneau.dungeon.core.edit;

import java.util.List;

import fr.communautedelanneau.dungeon.core.factory.monster.DefaultMonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

public class DungeonEditorService {

    private final Dungeon dungeon;
    private BudgetManager budgetManager;
    private final int initialBudget;

    public DungeonEditorService(Dungeon dungeon, BudgetManager budgetManager) {
        this.dungeon = dungeon;
        this.budgetManager = budgetManager;
        this.initialBudget = budgetManager.remaining();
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
                cell.getMonsters().clear();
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

        this.budgetManager = new BudgetManager(initialBudget);
    }

    public EditResult place(String tileId, Position pos) {

        // 2. Vérifier si la position est valide
        int height = this.dungeon.grid().height();
        int width = this.dungeon.grid().width();
        int x = pos.x();
        int y = pos.y();

        if (x < height && y < width && x >= 0 && y >= 0) {

        }
        else {
            return new EditResult("Position invalide : (" + x + "," + y + ") est hors de la grille " + width + "x" + height, false);
        }

        // 3. Création des tuiles et ajout dans dungeon
        //System.out.println("DEBUG DungeonEditor ligne 40 : tileid : ");
        int cost = 0;
        Cell cell = this.dungeon.grid().cellAt(pos);
        Tile tile = cell.getTile();

        if(!tile.type().equals("FloorTile")) {
            return new EditResult("Déjà un objet sur la case : (" + x + "," + y + ") :( , veuillez le remove avant d'en placer un autre !", false);
        }

        switch (tileId) {
            case "floor" -> {
                FloorTile floor = new FloorTile();
                cost = floor.cost();
                
                if (!this.budgetManager.canSpend(cost)) {
                    return new EditResult("Pas assez de budget ! (Coût: " + cost + ", Reste: " + budgetManager.remaining() + ")", false);
                }
                cell.setTile(floor);
            }

            case "trap" -> {
                TrapTile trap = new TrapTile();
                cost = trap.cost();
                
                if (!this.budgetManager.canSpend(cost)) {
                    return new EditResult("Pas assez de budget ! (Coût: " + cost + ", Reste: " + budgetManager + ")", false);
                }
                cell.setTile(trap);
            }

            case "wall" -> {
                WallTile wall = new WallTile();
                cost = wall.cost();
                
                if (!this.budgetManager.canSpend(cost)) {
                    return new EditResult("Pas assez de budget ! (Coût: " + cost + ", Reste: " + budgetManager + ")", false);
                }
                cell.setTile(wall);
            }

            case "entry" -> {
                remove_entry();
                place_new_entry(cell);
                //System.out.println("DEBUG DungeonEditor ligne 98 : cell.getTile().type() : " + cell.getTile().type());

            }

            case "treasure" -> {
                remove_treasure();
                place_new_treasure(cell);
                //System.out.println("DEBUG DungeonEditor ligne 98 : cell.getTile().type() : " + cell.getTile().type());

            }
        }

    // 4. On met à jour le buget
    this.budgetManager.spend(cost);

    // 5. On retourne le succès

    return new EditResult("Succès : " + tileId + " placé. (Reste : " + this.budgetManager.remaining() + ")", true);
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
            return new EditResult("Position invalide : (" + x + "," + y + ") est hors de la grille " + width + "x" + height, false);
        }

        // 3. Création des tuiles et ajout dans dungeon
        int cost = 0;
        Cell cell = this.dungeon.grid().cellAt(pos);
        Tile tile = cell.getTile();
        List<Monster> monsters = cell.getMonsters();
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
                return new EditResult("Impossible de supprimer l'entrée ! Cependant vous pouvez la déplacer via le mot-clé \"place entry x y\"", false);
            }

            case "TreasureTile" -> {
                return new EditResult("Impossible de supprimer le trésor ! Cependant vous pouvez la déplacer via le mot-clé \"place treasure x y\"", false);
            }
        }

        // La liste est vide, aucun monstre n'est présent
        if (!monsters.isEmpty()) {
            Monster lastMonster = monsters.get(monsters.size() - 1);
            cell.removeMonster(lastMonster);
            cost = lastMonster.getCost();
        }

     // 4. On met à jour le budget
    this.budgetManager.refund(cost);

    // 5. On retourne le succès
    return new EditResult("Succès : " + tile.type() + " retiré. (Reste : " + this.budgetManager.remaining() + ")", true);
    }

    public EditResult placeMonster(Position pos) {
        
        // 1. Vérifier si la position est valide
        int height = this.dungeon.grid().height();
        int width = this.dungeon.grid().width();
        int x = pos.x();
        int y = pos.y();

        if (x < height && y < width && x >= 0 && y >= 0) {

        }
        else {
            return new EditResult("Position invalide : (" + x + "," + y + ") est hors de la grille " + width + "x" + height, false);
        }

        Cell cell = this.dungeon.grid().cellAt(pos);
        Tile tile = cell.getTile();

        if(!tile.type().equals("FloorTile")) {
            return new EditResult("Déjà un objet sur la case : (" + x + "," + y + ") :( , veuillez le remove avant d'en placer un autre !", false);
        }

        MonsterCreator creator = new DefaultMonsterCreator();
        Monster monster = creator.createGoblin();
        int cost = monster.getCost();



        // Vérification du budget
        if (!this.budgetManager.canSpend(cost)) {
            return new EditResult("Pas assez de budget ! (Coût: " + cost + ", Reste: " + budgetManager.remaining() + ")", false);
        }
        
        // Monstre accepté !
        cell.addMonster(monster);

        // 4. On met à jour le buget
        this.budgetManager.spend(cost);
        
        return new EditResult("Succès : " + monster.type() + " placé. (Reste : " + this.budgetManager.remaining() + ")", true);

    }



 
}