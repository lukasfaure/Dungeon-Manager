package fr.communautedelanneau.dungeon.core.model.monster;
import fr.communautedelanneau.dungeon.core.model.Occupant;

public abstract class Monster implements Occupant {
    private int hp;
    private int portee;
    private final int cost;

    public Monster(int hp,int portee,int cost){
        this.hp=hp;
        this.portee=portee;
        this.cost=cost;
    }

    public abstract String type();

    public abstract void applyDamage(int damage);

    public abstract int attack();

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

    public int getPortee(){
        return portee;
    }

    public void setPortee(int p){
        this.portee=p;
    }

    public int getCost() {
        return cost;
    }

}