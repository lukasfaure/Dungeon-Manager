package fr.communautedelanneau.dungeon.core.model.hero;
import fr.communautedelanneau.dungeon.core.model.Cell;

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
        setHp(Math.max(0, getHp() - (int)(damage*0.5)));
    }
    
}