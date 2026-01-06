package fr.communautedelanneau.dungeon.core.model.hero;

import fr.communautedelanneau.dungeon.core.model.Cell;

public abstract class Hero {
    private int hp;
    private Cell cell;

    public Hero(int hp,Cell cell){
        this.hp=hp;
        this.cell=cell;
        if (this.cell != null) {
            this.cell.setHero(this);
        }
    }

    public abstract void applyDamage(int damage);

    public abstract int attack();

    public void moveTo(Cell newCell) {
        if (this.cell != null) {
            this.cell.setHero(null);
        }
        this.cell = newCell;
        if (this.cell != null) {
            this.cell.setHero(this);
        }
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public Cell getCell(){
        return cell;
    }

    public void setCell(Cell cell){
        this.cell=cell;
    }
}