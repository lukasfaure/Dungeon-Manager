package fr.communautedelanneau.dungeon.core.persistence.dto;

public class TrapTileDto extends TileSaveDto {
    public int damage;

    public TrapTileDto() {
        super();
    }

    public TrapTileDto(int damage, int cost) {
        this.damage = damage;
        this.cost = cost; // On remplit le champ hérité de TileSaveDto
    }
}
