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
    

    // 32x32 entrée en (0;0) et treasure en (31,31)
    public static Dungeon createDefault(){
        return create(16,16, new Position(0, 0), new Position(15, 15));
    }

    public void updateGrid(Grid newGrid) {
        this.grid = newGrid; // Permet de changer la grille physiquement
    }
    
}