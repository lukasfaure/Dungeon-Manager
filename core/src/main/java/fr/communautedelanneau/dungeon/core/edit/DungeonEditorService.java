package fr.communautedelanneau.dungeon.core.edit;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

public class DungeonEditorService {

    private final Dungeon dungeon;
    private int currentBudget;

    public DungeonEditorService(Dungeon dungeon) {
        this.dungeon = dungeon;
        this.currentBudget = 100;
    }

    public void setCurrentBudget(int currentBudget) {
        this.currentBudget = currentBudget;
    }

    // C'est cette méthode que PlaceCommand appelle !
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
        System.out.println("DEBUG DungeonEditor ligne 40 : tileid : ");
        int cost = 0;
        Cell cell = this.dungeon.grid().cellAt(pos);

        switch (tileId) {
            case "floor" -> {
                FloorTile floor = new FloorTile();
                cost = floor.cost();
                
                if (this.currentBudget < cost) {
                    return new EditResult("Pas assez de budget ! (Coût: " + cost + ", Reste: " + currentBudget + ")", false);
                }
                cell.setTile(floor);
                System.out.println("DEBUG DungeonEditor ligne 76 : " + floor.type());
            }

            case "trap" -> {
                TrapTile trap = new TrapTile();
                cost = trap.cost();
                
                if (this.currentBudget < cost) {
                    return new EditResult("Pas assez de budget ! (Coût: " + cost + ", Reste: " + currentBudget + ")", false);
                }
                cell.setTile(trap);
                System.out.println("DEBUG DungeonEditor ligne 76 : " + trap.type());
            }

            case "wall" -> {
                WallTile wall = new WallTile();
                cost = wall.cost();
                
                if (this.currentBudget < cost) {
                    return new EditResult("Pas assez de budget ! (Coût: " + cost + ", Reste: " + currentBudget + ")", false);
                }
                cell.setTile(wall);
                System.out.println("DEBUG DungeonEditor ligne 76 : " + wall.type());
            }
        }

        // 4. On met à jour le portefeuille (CRUCIAL !)
    this.currentBudget = this.currentBudget - cost;

    // 5. On retourne le succès
    return new EditResult("Succès : " + tileId + " placé. (Reste : " + this.currentBudget + ")", true);
    }




    // C'est cette méthode que RemoveCommand appelle !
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
        FloorTile floor = new FloorTile();

        switch (tile.type()) {
            case "FloorTile" -> {
                cost = tile.cost();
                setCurrentBudget(currentBudget + cost);
                cell.setTile(floor);

                //System.out.println("DEBUG DungeonEditor ligne 76 : " + floor.type());
            }

            case "TrapTile" -> {
                cost = tile.cost();
                setCurrentBudget(currentBudget + cost);
                cell.setTile(floor);

                System.out.println("DEBUG DungeonEditor ligne 76 : " + tile.type());
            }

            case "WallTile" -> {
                cost = tile.cost();
                setCurrentBudget(currentBudget + cost);
                cell.setTile(floor);

                //System.out.println("DEBUG DungeonEditor ligne 76 : " + wall.type());
            }
        }

        // 4. On met à jour le portefeuille (CRUCIAL !)
    this.currentBudget = this.currentBudget - cost;

    // 5. On retourne le succès
    return new EditResult("Succès : " + tile.type() + " retiré. (Reste : " + this.currentBudget + ")", true);
    }

    // C'est cette méthode que ShowCommand appelle !
    public int remainingBudget() {
        return this.currentBudget; // Exemple
    }
 
}