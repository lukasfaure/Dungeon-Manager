package fr.communautedelanneau.dungeon.core.model.visitor;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Occupant;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

public final class DamageVisitor implements TileVisitor {

    public DamageVisitor() {
        // constructeur vide volontaire
    }

    @Override
    public void visit(FloorTile tile, Cell cell) {
        // pas d'effet
    }

    @Override
    public void visit(WallTile tile, Cell cell) {
        // pas d'effet
    }

    @Override
    public void visit(EntryTile tile, Cell cell) {
        // pas d'effet
    }

    @Override
    public void visit(TreasureTile tile, Cell cell) {
        // pas d'effet (victoire gérée ailleurs)
    }

    @Override
    public void visit(TrapTile tile, Cell cell) {
        Occupant occupant = cell.getOccupant();
        if (occupant == null) {
            return;
        }

        int damage = tile.damage();              
        int newHp = Math.max(0, occupant.getHp() - damage);
        occupant.setHp(newHp);
    }
}