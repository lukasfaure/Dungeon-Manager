package fr.communautedelanneau.dungeon.core.model.monster;

public class Urukhai extends Monster {

    public Urukhai() {
         super(80, 1, 20); 
    }

    @Override
    public int attack() {
        return 25;
    }

    @Override
    public void applyDamage(int damage) {
        int finalDamage = Math.max(0, damage - 2);
        setHp(Math.max(0, getHp() - finalDamage));
    }

    @Override
    public String type(){
        return "urukhai";
    }
}