package fr.communautedelanneau.dungeon.core.model;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;

public final class Dungeon {

    private Grid grid;
    private Position entry;
    private Position treasure;

    private Dungeon(Grid grid, Position entry, Position treasure){
        this.grid = grid;
        this.entry = entry;
        this.treasure = treasure;
    }

    public Grid grid(){return grid;}

    public Position entry(){return entry;}

    public Position treasure(){return treasure;}

    public void setEntry(Position new_entry){
        this.entry = new_entry;
    }

    public void setTreasure(Position new_treasure){
        this.treasure = new_treasure;
    }

    public static Dungeon create(int width, int height, Position entry, Position treasure){
        Grid grid = new Grid(width, height);

        if (!grid.isInside(entry)) {
            throw new IllegalArgumentException("Entry out of bounds: " + entry);
        }
        if (!grid.isInside(treasure)) {
            throw new IllegalArgumentException("Treasure out of bounds: " + treasure);
        }

        // On pose les tuiles spéciales
        grid.cellAt(entry).setTile(new EntryTile());
        grid.cellAt(treasure).setTile(new TreasureTile());

        return new Dungeon(grid, entry, treasure);
    }
    

    // 8x8 entrée en (0;0) et treasure en (7,7)
    public static Dungeon createDefault(){
        return create(8,8, new Position(0, 0), new Position(7, 7));
    }

    public void updateGrid(Grid newGrid) {
        this.grid = newGrid; // Permet de changer la grille physiquement
    }

    /**
     * Place l'entrée à une nouvelle position.
     * @param newEntry Nouvelle position de l'entrée
     * @param tileCreator Factory pour créer les tuiles
     */
    public void placeEntry(Position newEntry, fr.communautedelanneau.dungeon.core.factory.tile.TileCreator tileCreator) {
        if (!grid.isInside(newEntry)) {
            throw new IllegalArgumentException("Entry position out of bounds: " + newEntry);
        }
        
        // Retirer l'ancienne entrée
        if (entry != null && grid.isInside(entry)) {
            grid.cellAt(entry).setTile(tileCreator.createFloor());
        }
        
        // Placer la nouvelle entrée
        grid.cellAt(newEntry).setTile(tileCreator.createEntry());
        this.entry = newEntry;
    }

    /**
     * Place le trésor à une nouvelle position.
     * @param newTreasure Nouvelle position du trésor
     * @param tileCreator Factory pour créer les tuiles
     */
    public void placeTreasure(Position newTreasure, fr.communautedelanneau.dungeon.core.factory.tile.TileCreator tileCreator) {
        if (!grid.isInside(newTreasure)) {
            throw new IllegalArgumentException("Treasure position out of bounds: " + newTreasure);
        }
        
        // Retirer l'ancien trésor
        if (treasure != null && grid.isInside(treasure)) {
            grid.cellAt(treasure).setTile(tileCreator.createFloor());
        }
        
        // Placer le nouveau trésor
        grid.cellAt(newTreasure).setTile(tileCreator.createTreasure());
        this.treasure = newTreasure;
    }
    
}
