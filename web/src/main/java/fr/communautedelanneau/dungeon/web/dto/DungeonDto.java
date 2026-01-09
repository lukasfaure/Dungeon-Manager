package fr.communautedelanneau.dungeon.web.dto;

public record DungeonDto(
        int width,
        int height,
        PositionDto entry,
        PositionDto treasure,
        String[] rows
) { }