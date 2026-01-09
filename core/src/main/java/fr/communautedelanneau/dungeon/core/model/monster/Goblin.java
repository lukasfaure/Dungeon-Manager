package fr.communautedelanneau.dungeon.core.model.monster;

public class Goblin extends Monster {
    public Goblin() {
        super(45, 1, 15);
    }

    @Override
    public int attack() {
        return 12;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - damage));
    }

    @Override
    public String type(){
        return MonsterType.GOBLIN.id();
    }
}
