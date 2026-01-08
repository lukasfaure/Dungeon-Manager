package fr.communautedelanneau.dungeon.core.persistence.dto;

public class EditorSaveDto {
    public DungeonSaveDto dungeon;
    public int currentBudget;

    public EditorSaveDto() {}

    public EditorSaveDto(DungeonSaveDto dungeon, int currentBudget) {
        this.dungeon = dungeon;
        this.currentBudget = currentBudget;
    }
}
