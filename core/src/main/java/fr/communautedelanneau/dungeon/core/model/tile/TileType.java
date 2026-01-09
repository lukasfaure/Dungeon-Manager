package fr.communautedelanneau.dungeon.core.model.tile;

import java.util.HashMap;
import java.util.Map;

import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;

public enum TileType {
    FLOOR("floor", "FloorTile", '.', true),
    WALL("wall", "WallTile", '#', true),
    TRAP("trap", "TrapTile", '^', true),
    ENTRY("entry", "EntryTile", 'E', false),
    TREASURE("treasure", "TreasureTile", 'T', false);

    private static final Map<String, TileType> BY_CORE_ID = new HashMap<>();
    private static final Map<String, TileType> BY_WEB_ID = new HashMap<>();

    static {
        for (TileType type : values()) {
            BY_CORE_ID.put(normalize(type.coreId), type);
            BY_WEB_ID.put(normalize(type.webId), type);
        }
    }

    private final String coreId;
    private final String webId;
    private final char symbol;
    private final boolean removable;

    TileType(String coreId, String webId, char symbol, boolean removable) {
        this.coreId = coreId;
        this.webId = webId;
        this.symbol = symbol;
        this.removable = removable;
    }

    public String coreId() {
        return coreId;
    }

    public String webId() {
        return webId;
    }

    public char symbol() {
        return symbol;
    }

    public boolean isRemovable() {
        return removable;
    }

    public Tile create(TileCreator creator) {
        return switch (this) {
            case FLOOR -> creator.createFloor();
            case WALL -> creator.createWall();
            case TRAP -> creator.createTrap();
            case ENTRY -> creator.createEntry();
            case TREASURE -> creator.createTreasure();
        };
    }

    public static TileType fromCoreId(String id) {
        TileType type = BY_CORE_ID.get(normalize(id));
        if (type == null) {
            throw new IllegalArgumentException("Unknown tile id: " + id);
        }
        return type;
    }

    public static TileType fromWebId(String id) {
        TileType type = BY_WEB_ID.get(normalize(id));
        if (type == null) {
            throw new IllegalArgumentException("Unknown tile web id: " + id);
        }
        return type;
    }

    public static TileType fromTile(Tile tile) {
        TileType type = tryFromTile(tile);
        if (type == null) {
            throw new IllegalArgumentException("Unknown tile type: " + tile);
        }
        return type;
    }

    public static TileType tryFromTile(Tile tile) {
        if (tile instanceof FloorTile) return FLOOR;
        if (tile instanceof WallTile) return WALL;
        if (tile instanceof TrapTile) return TRAP;
        if (tile instanceof EntryTile) return ENTRY;
        if (tile instanceof TreasureTile) return TREASURE;
        return null;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}
