package fr.communautedelanneau.dungeon.core.model.hero;

import fr.communautedelanneau.dungeon.core.model.Cell;

public abstract Class Hero {
    private int hp;
    private Cell cell;

    public Hero(int hp,Cell cell){
        this.hp=hp;
        this.cell=cell;
    }

    public abstract void applyDamage(int damage);

    public abstract int attack();

    public boolean isDead() {
        return hp <= 0;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public Position getCell(){
        return cell;
    }

    public void setCell(Cell cell){
        this.cell=cell;
    }
}