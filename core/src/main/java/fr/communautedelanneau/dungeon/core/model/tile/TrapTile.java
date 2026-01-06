package fr.communautedelanneau.dungeon.core.model.tile;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;
//import fr.communautedelanneau.dungeon.core.model.effect.Effect;

public class TrapTile implements Tile {

    private final int damage;
    private final int cost;
    //private final List<Effect> effects = new ArrayList<>();

    public TrapTile(int damage, int cost) {
        this.damage = damage;
        this.cost = cost;
        //this.effects = effects;
    }

    public int damage() {
        return damage;
    }
    /* 
    public List<Effect> effects() {
        return effects;
    }
    */
    @Override
    public String type() {
        return "TrapTile";
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public int cost() {
        return cost;
    }

    @Override
    public void accept(TileVisitor visitor, Cell cell) {
        visitor.visit(this, cell);
    }
    
}
