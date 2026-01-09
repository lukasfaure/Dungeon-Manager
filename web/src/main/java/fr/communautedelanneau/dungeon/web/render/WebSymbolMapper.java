package fr.communautedelanneau.dungeon.web.render;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TileType;

public final class WebSymbolMapper {

    private WebSymbolMapper() {}

     public static char symbolOf(Cell cell) {
       if (cell.getOccupant() != null) return 'H';
       if (cell.getMonsters() != null) return 'M';
        Tile tile = cell.getTile();

        TileType type = TileType.tryFromTile(tile);
        if (type != null) return type.symbol();

        return '?'; // tuile inconnue (extension future)
    }

    public static String legend() {
        return """
                Legend:
                  . = FloorTile
                  # = WallTile
                  ^ = TrapTile
                  E = EntryTile
                  T = TreasureTile
                  H = Hero
                  M = Monster (one or more)
                """;
    }

}
