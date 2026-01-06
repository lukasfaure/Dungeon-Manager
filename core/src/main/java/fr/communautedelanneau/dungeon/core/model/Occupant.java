package fr.communautedelanneau.dungeon.core.model;

public interface Occupant{
    int getHp();
    boolean isDead();
    void setHp(int hp);
}