package fr.communautedelanneau.dungeon.core.model.monster;

public class Goblin extends Monster {
    public Goblin() {
        super(30, 1, 5);
    }

    @Override
    public int attack() {
        return 10;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - damage));
    }

    @Override
    public String type(){
        return "goblin";
    }
}