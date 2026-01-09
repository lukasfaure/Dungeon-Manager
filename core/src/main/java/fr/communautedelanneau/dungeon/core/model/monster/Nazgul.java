package fr.communautedelanneau.dungeon.core.model.monster;

public class Nazgul extends Monster {
    public Nazgul() {
        super(140, 2, 70);
    }

    @Override
    public int attack() {
        return 35;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - damage));
    }

    @Override
    public String type(){
        return MonsterType.NAZGUL.id();
    }
}
