package fr.communautedelanneau.dungeon.core.model;

import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.monster.Monster; 
import java.util.ArrayList;
import java.util.List;

public class Cell {
    private final Position position;
    private Tile tile;
    private Hero hero;
    private final List<Monster> monsters = new ArrayList<>();

    public Cell(Position position,Tile tile) {
        this.position = position;
        this.tile = tile;
    }

    public Position getPosition() { 
        return position; 
    }

    public void setPosition(Position position) { 
        this.position=position; 
    }

    public Tile getTile() { 
        return tile; 
    }

    public void setTile(Tile t) { 
        this.tile = t;
    }

    public Hero getHero() { 
        return hero; 
    }

    public void setHero(Hero h) { 
        this.hero = h; 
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
}