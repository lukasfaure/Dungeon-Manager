package fr.communautedelanneau.dungeon.core.model.hero;

public class Gimli extends Hero{

    public Gimli(){
        super(200);
    }

    @Override
    public int attack() {
        return 50;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - (int)(damage*0.5)));
    }

    @Override
    public String type(){
        return "gimli";
    }
    
}