package fr.communautedelanneau.dungeon.core.persistence.dto;

import java.util.List;

public class DungeonSaveDto {
    public int width;
    public int height;
    public PositionDto entry;
    public PositionDto treasure;
    public List<CellSaveDto> cells;

    public DungeonSaveDto() {}
    public DungeonSaveDto(int width, int height, PositionDto entry, PositionDto treasure, List<CellSaveDto> cells) {
        this.width = width;
        this.height = height;
        this.entry = entry;
        this.treasure = treasure;
        this.cells = cells;
    }
}

