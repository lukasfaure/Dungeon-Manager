package fr.communautedelanneau.dungeon.core.model.tile;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.visitor.TileVisitor;

public interface Tile {
    String type();
    boolean isWalkable();
    int cost();
    void accept(TileVisitor visitor, Cell cell);

    default TileType tileType() {
        return TileType.fromTile(this);
    }
    
    /**
     * Indique si cette tuile est consommable (disparaît après usage).
     * @return true si la tuile doit être remplacée après usage
     */
    default boolean isConsumable() {
        return false;
    }

    /**
     * Retourne la tuile de remplacement après consommation.
     * @param tileCreator Factory pour créer la tuile de remplacement
     * @return La tuile de remplacement, ou null si pas de remplacement
     */
    default Tile consume(fr.communautedelanneau.dungeon.core.factory.tile.TileCreator tileCreator) {
        return null;
    }
}
