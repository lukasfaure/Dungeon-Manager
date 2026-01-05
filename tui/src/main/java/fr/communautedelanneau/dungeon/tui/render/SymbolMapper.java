package fr.communautedelanneau.dungeon.tui.render;

import fr.communautedelanneau.dungeon.model.Cell;
import fr.communautedelanneau.dungeon.model.Tile;



public final class SymbolMapper {

    private SymbolMapper() {}

    public static char symbolOf(Cell cell) {
        if (cell.hero() != null) return 'H';
        if (cell.monsters() != null && !cell.monsters().isEmpty()) return 'M';

        Tile tile = cell.tile();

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