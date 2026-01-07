package fr.communautedelanneau.dungeon.tui.render;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.monster.Goblin;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.monster.Nazgul;
import fr.communautedelanneau.dungeon.core.model.monster.Urukhai;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;



public final class SymbolMapper {

    private SymbolMapper() {}

    public static char symbolOf(Cell cell) {
      if (cell.getOccupant() != null) return 'H';
      if (cell.getMonsters() != null) {
        Monster monster = cell.getMonsters();
        if (monster instanceof Goblin) return 'G';
        if (monster instanceof Nazgul) return 'N';
        if (monster instanceof Urukhai) return 'U';
       }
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
                  M = Monster (only one)
                """;
    }
}