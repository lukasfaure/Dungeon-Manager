package fr.communautedelanneau.dungeon.core.model.hero;

public class Aragorn extends Hero{

    public Aragorn(){
        super(120);
    }

    @Override
    public int attack() {
        return 40;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - damage));
    }

    @Override
    public String type(){
        return "aragorn";
    }

}
