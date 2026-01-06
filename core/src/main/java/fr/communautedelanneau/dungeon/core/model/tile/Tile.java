package fr.communautedelanneau.dungeon.core.model.tile;

public interface Tile {
    String type();
    boolean isWalkable();
    int cost();
    void accept(TileVisitor visitor);
}