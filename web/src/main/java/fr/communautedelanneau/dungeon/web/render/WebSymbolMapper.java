package fr.communautedelanneau.dungeon.web.render;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

public final class WebSymbolMapper {

    private WebSymbolMapper() {}

     public static char symbolOf(Cell cell) {
       if (cell.getOccupant() != null) return 'H';
       if (!cell.getMonsters().isEmpty()) return 'M';
        Tile tile = cell.getTile();

        if (tile instanceof EntryTile) return 'E';
        if (tile instanceof TreasureTile) return 'T';
        if (tile instanceof WallTile) return '#';
        if (tile instanceof TrapTile) return '^';
        if (tile instanceof FloorTile) return '.';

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
