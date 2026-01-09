package fr.communautedelanneau.dungeon.core.model.monster;

public class Urukhai extends Monster {

    public Urukhai() {
         super(120, 1, 40); 
    }

    @Override
    public int attack() {
        return 28;
    }

    @Override
    public void applyDamage(int damage) {
        int finalDamage = Math.max(0, damage - 3);
        setHp(Math.max(0, getHp() - finalDamage));
    }

    @Override
    public String type(){
        return MonsterType.URUKHAI.id();
    }
}
