package fr.communautedelanneau.dungeon.core.factory.tile;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TileType;

public final class TileRegistry {
    private final Map<String, Supplier<Tile>> tiles = new HashMap<>();

    public TileRegistry(TileCreator creator) {
        for (TileType type : TileType.values()) {
            register(type, () -> type.create(creator));
        }
    }

    public void register(TileType type, Supplier<Tile> factory) {
        register(type.coreId(), factory);
    }

    public void register(String name, Supplier<Tile> factory) {
        if (name == null || factory == null) {
            throw new IllegalArgumentException("Tile registry entry cannot be null.");
        }
        tiles.put(normalizeKey(name), factory);
    }

    public Tile create(String name) {
        Supplier<Tile> factory = tiles.get(normalizeKey(name));
        if (factory == null) {
            throw new IllegalArgumentException("Type de tuile inconnu : " + name);
        }
        return factory.get();
    }

    public boolean has(String name) {
        return tiles.containsKey(normalizeKey(name));
    }

    public static String normalizeKey(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }
}
