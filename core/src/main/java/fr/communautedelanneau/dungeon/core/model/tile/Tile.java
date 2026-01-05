package fr.communautedelanneau.dungeon.core.model.tile;

public interface Tile {
    TileType type();
    boolean isWalkable();
    int cost();
    void accept(TileVisitor visitor);
}