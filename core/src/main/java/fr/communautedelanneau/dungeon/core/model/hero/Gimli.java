package fr.communautedelanneau.dungeon.core.model.hero;
import fr.communautedelanneau.dungeon.core.model.Position;

public class Gimli extends Hero{

    public Gimli(Cell cell){
        super(200,cell);
    }

    @Override
    public int attack() {
        return 50;
    }

    @Override
    public void applyDamage(int damage) {
        setHealth(Math.max(0, getHealth() - (damage*0.5)));
    }
    
}