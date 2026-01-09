package fr.communautedelanneau.dungeon.core.model;

import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;

/**
 * Builder pour construire des donjons avec validation.
 * Permet une construction fluide et validée.
 */
public final class DungeonBuilder {
    private int width = 8;
    private int height = 8;
    private Position entry;
    private Position treasure;
    private TileCreator tileCreator;

    /**
     * Définit la taille du donjon.
     * @param width Largeur (doit être > 0)
     * @param height Hauteur (doit être > 0)
     * @return this pour le chaînage
     */
    public DungeonBuilder size(int width, int height) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("Size must be positive: " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        return this;
    }

    /**
     * Définit la position de l'entrée.
     * @param entry Position de l'entrée
     * @return this pour le chaînage
     */
    public DungeonBuilder entry(Position entry) {
        this.entry = entry;
        return this;
    }

    /**
     * Définit la position du trésor.
     * @param treasure Position du trésor
     * @return this pour le chaînage
     */
    public DungeonBuilder treasure(Position treasure) {
        this.treasure = treasure;
        return this;
    }

    /**
     * Définit le TileCreator à utiliser (optionnel).
     * @param tileCreator Factory pour créer les tuiles
     * @return this pour le chaînage
     */
    public DungeonBuilder tileCreator(TileCreator tileCreator) {
        this.tileCreator = tileCreator;
        return this;
    }

    /**
     * Construit le donjon avec validation.
     * @return Un donjon valide
     * @throws IllegalArgumentException si les positions sont invalides
     */
    public Dungeon build() {
        // Valeurs par défaut si non spécifiées
        if (entry == null) {
            entry = new Position(0, 0);
        }
        if (treasure == null) {
            treasure = new Position(width - 1, height - 1);
        }
        
        // Validation des positions
        if (entry.x() < 0 || entry.x() >= width || entry.y() < 0 || entry.y() >= height) {
            throw new IllegalArgumentException(
                "Entry position out of bounds: " + entry + " for size " + width + "x" + height);
        }
        if (treasure.x() < 0 || treasure.x() >= width || treasure.y() < 0 || treasure.y() >= height) {
            throw new IllegalArgumentException(
                "Treasure position out of bounds: " + treasure + " for size " + width + "x" + height);
        }
        
        // Validation : entrée et trésor ne doivent pas être au même endroit
        if (entry.equals(treasure)) {
            throw new IllegalArgumentException(
                "Entry and treasure cannot be at the same position: " + entry);
        }
        
        // Création du donjon
        Dungeon dungeon = Dungeon.create(width, height, entry, treasure);
        
        return dungeon;
    }

    /**
     * Crée un builder avec des valeurs par défaut.
     * @return Un nouveau builder
     */
    public static DungeonBuilder create() {
        return new DungeonBuilder();
    }
}
