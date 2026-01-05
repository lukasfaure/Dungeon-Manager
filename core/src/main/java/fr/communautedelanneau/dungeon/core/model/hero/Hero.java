package fr.communautedelanneau.dungeon.core.model.hero;

public abstract Class Hero {
    private int hp;
    private Position position;

    public Hero(int hp,Position position){
        this.hp=hp;
        this.position=position;
    }

    public abstract void applyDamage(int damage);

    public abstract int attack();

    public boolean isDead() {
        return hp <= 0;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int health) {
        this.hp = hp;
    }

    public Position getPosition(){
        return position;
    }

    public void setPosition(Position position){
        this.position=position;
    }

    public abstract Hero copy();

}