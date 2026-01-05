package fr.communautedelanneau.dungeon.core.model.hero;

public class Gimli extends Hero{

    public Gimli(Position position){
        super(200,position);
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