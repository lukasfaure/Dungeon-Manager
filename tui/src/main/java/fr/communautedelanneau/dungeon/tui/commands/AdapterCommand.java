package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class AdapterCommand {

    public static Tile createFrom(String tileId) {
        return switch (tileId.toLowerCase()) {
            case "wall" -> new WallTile();
            case "trap" -> new TrapTile();
            case "floor" -> new FloorTile();
            default -> throw new IllegalArgumentException(Ansi.RED+"Unknown tile type: " + tileId+Ansi.RESET);
        };
    }
    
    // Méthode utilitaire pour connaitre le prix SANS instancier l'objet
    // (Utile si vous gardez le budget dans le service mais la création ici)
    public static int getCost(String tileId) {
         return switch (tileId.toLowerCase()) {
            case "wall" -> 10;
            case "trap" -> 20;
            case "floor" -> 5;
            default -> 0;
        };
    }
}
