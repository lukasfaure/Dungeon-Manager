package fr.communautedelanneau.dungeon.core.model.hero;
import fr.communautedelanneau.dungeon.core.model.Position;

public class Aragorn extends Hero{

    public Aragorn(Cell cell){
        super(100,cell);
    }

    @Override
    public int attack() {
        return 150;
    }

    @Override
    public void applyDamage(int damage) {
        setHealth(Math.max(0, getHealth() - damage))
    }

}