package fr.communautedelanneau.dungeon.core.model;
import java.util.ArrayList;
import java.util.List;

import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;

public class Cell {
    private final Position position;
    private Tile tile;
    private Occupant herooccupant;
    private final List<Monster> monsters = new ArrayList<>();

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

    public List<Monster> getMonsters() { 
        return monsters;
    }
    
    public void addMonster(Monster m) {
        if (!monsters.contains(m)) {
            monsters.add(m);
        }
    }

    public void removeMonster(Monster m) {
        monsters.remove(m);
    }

    public boolean isEmpty() {
        return herooccupant == null && monsters.isEmpty();
    }

}