package fr.communautedelanneau.dungeon.core.model.monster;

public class Nazgul extends Monster {
    public Nazgul() {
        super(150, 3, 50);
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
        return "nazgul";
    }
}