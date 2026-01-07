package fr.communautedelanneau.dungeon.web.adapter;

import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;

public final class WebTileAdapter {

    // Valeurs par défaut (cost va disparaître plus tard)
    private static final int DEFAULT_COST = 0;
    private static final int DEFAULT_TRAP_DAMAGE = 10;

    private static final TileCreator CREATOR = new DefaultTileCreator();

    private WebTileAdapter() {}

    public static Tile toTile(String tileId) {
        if (tileId == null) throw new IllegalArgumentException("tileId is null");

        return switch (tileId.trim().toLowerCase()) {
            case "floortile", "floor" -> CREATOR.createFloor(DEFAULT_COST);
            case "walltile", "wall" -> CREATOR.createWall(DEFAULT_COST);
            case "traptile", "trap" -> CREATOR.createTrap(DEFAULT_TRAP_DAMAGE, DEFAULT_COST);
            case "entrytile", "entry" -> CREATOR.createEntry(DEFAULT_COST);
            case "treasuretile", "treasure" -> CREATOR.createTreasure(DEFAULT_COST);
            default -> throw new IllegalArgumentException("Unknown tile: " + tileId);
        };
    }
}