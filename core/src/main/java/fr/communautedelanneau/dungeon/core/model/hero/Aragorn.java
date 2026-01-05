package fr.communautedelanneau.dungeon.core.model.hero;

public class Aragorn extends Hero{

    public Aragorn(Position position){
        super(100,position);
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