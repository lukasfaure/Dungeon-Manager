package fr.communautedelanneau.dungeon.core.model.visitor;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

public interface TileVisitor {
    void visit(FloorTile tile, Cell cell);
    void visit(TrapTile tile, Cell cell);
    void visit(WallTile tile, Cell cell);
    void visit(EntryTile tile, Cell cell);
    void visit(TreasureTile tile, Cell cell);
}
