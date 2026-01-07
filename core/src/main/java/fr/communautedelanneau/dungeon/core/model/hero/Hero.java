package fr.communautedelanneau.dungeon.core.model.hero;

import fr.communautedelanneau.dungeon.core.model.Occupant;

public abstract class Hero implements Occupant {
    private int hp;

    public Hero(int hp){
        this.hp=hp;
    }

    public abstract void applyDamage(int damage);

    public abstract int attack();

    public abstract String type();

    @Override
    public boolean isDead() {
        return hp <= 0;
    }

    @Override
    public int getHp() {
        return hp;
    }

    @Override
    public void setHp(int hp) {
        this.hp = hp;
    }

}