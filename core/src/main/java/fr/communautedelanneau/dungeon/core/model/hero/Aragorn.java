package fr.communautedelanneau.dungeon.core.model.hero;
import fr.communautedelanneau.dungeon.core.model.Cell;

public class Aragorn extends Hero{

    public Aragorn(){
        super(100);
    }

    @Override
    public int attack() {
        return 150;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - damage));
    }

}