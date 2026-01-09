package fr.communautedelanneau.dungeon.core.model.hero;

public class Gimli extends Hero{

    public Gimli(){
        super(170);
    }

    @Override
    public int attack() {
        return 30;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - (int)(damage*0.65)));
    }

    @Override
    public String type(){
        return "gimli";
    }
    
}
