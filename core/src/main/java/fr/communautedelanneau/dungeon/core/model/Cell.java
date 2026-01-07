package fr.communautedelanneau.dungeon.core.model;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;

public class Cell {
    private final Position position;
    private Tile tile;
    private Occupant herooccupant;
    private Monster monsters = null;

    public Cell(Position position,Tile tile) {
        this.position = position;
        this.tile = tile;
        this.herooccupant=null;
    }

    public Position getPosition() { 
        return position; 
    }

    public Tile getTile() { 
        return tile; 
    }

    public void setTile(Tile t) { 
        this.tile = t;
    }

    public Occupant getOccupant() { 
        return herooccupant; 
    }

    public void setOccupant(Occupant o) { 
        this.herooccupant = o; 
    }

    public Monster getMonsters() { 
        return monsters;
    }
    
    public void addMonster(Monster m) {
        this.monsters = m;
    }

    public void removeMonster(Monster m) {
        this.monsters = null;
    }

    public void clearMonsters() {
        this.monsters = null;
    }

    public boolean isEmpty() {
        return (herooccupant == null && monsters == null);
    }

}