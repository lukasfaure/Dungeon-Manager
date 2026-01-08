package fr.communautedelanneau.dungeon.core.persistence.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        
        // Stock le type qui n'est pas un attribut
        @JsonSubTypes.Type(value = FloorTileDto.class, name = "FloorTile"),
        @JsonSubTypes.Type(value = WallTileDto.class, name = "WallTile"),
        @JsonSubTypes.Type(value = EntryTileDto.class, name = "EntryTile"),
        @JsonSubTypes.Type(value = TreasureTileDto.class, name = "TreasureTile"),
        @JsonSubTypes.Type(value = TrapTileDto.class, name = "TrapTile")
})
public abstract class TileSaveDto {
    public int cost; 
    public TileSaveDto() {}
    public TileSaveDto(int cost) { this.cost = cost; }
}