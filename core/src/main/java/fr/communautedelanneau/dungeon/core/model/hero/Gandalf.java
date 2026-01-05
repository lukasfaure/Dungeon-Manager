package fr.communautedelanneau.dungeon.core.model.hero;

import fr.communautedelanneau.dungeon.core.model.Cell;

public class Gandalf extends Hero{

    public Gandalf(Cell cell){
        super(150,cell);
    }

    @Override
    public int attack() {
        return 100;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - (int)(damage*0.7)));
    }
    
}