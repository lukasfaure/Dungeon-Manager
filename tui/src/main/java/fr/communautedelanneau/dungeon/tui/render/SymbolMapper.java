package fr.communautedelanneau.dungeon.tui.render;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.monster.MonsterType;
import fr.communautedelanneau.dungeon.core.model.tile.TileType;



public final class SymbolMapper {

    private SymbolMapper() {}

    public static char symbolOf(Cell cell) {
      if (cell.getOccupant() != null) return 'H';
      if (cell.getMonsters() != null) {
        Monster monster = cell.getMonsters();
        MonsterType type = MonsterType.tryFromId(monster.type());
        if (type != null) return type.symbol();
        return 'M';
       }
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
                  G = Goblin
                  N = Nazgul
                  U = Urukhai
                """;
    }
}
