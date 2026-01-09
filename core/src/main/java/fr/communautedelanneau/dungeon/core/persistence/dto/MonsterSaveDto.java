package fr.communautedelanneau.dungeon.core.persistence.dto;

public class MonsterSaveDto {
    public String type;
    public int portee;
    public int hp;
    public int cost;

    public MonsterSaveDto() {}

    public MonsterSaveDto(String type, int portee, int cost, int hp) {
        this.type = type;
        this.portee = portee;
        this.cost = cost;
        this.hp = hp;
    }
}