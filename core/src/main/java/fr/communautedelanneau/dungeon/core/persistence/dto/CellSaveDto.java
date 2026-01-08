package fr.communautedelanneau.dungeon.core.persistence.dto;

public class CellSaveDto {
    public int x;
    public int y;
    public TileSaveDto tile;
    public MonsterSaveDto monster;

    public CellSaveDto() {}
    public CellSaveDto(int x, int y, TileSaveDto tile, MonsterSaveDto monster) {
        this.x = x;
        this.y = y;
        this.tile = tile;
        this.monster = monster;
    }
}
