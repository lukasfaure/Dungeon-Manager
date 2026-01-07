package fr.communautedelanneau.dungeon.web.adapter;

public final class WebTileAdapter {

    private WebTileAdapter() {}

    /** Convertit les types UI ("WallTile") vers les ids attendus par le core ("wall"). */
    public static String toCoreTileId(String webTileType) {
        if (webTileType == null || webTileType.isBlank()) {
            throw new IllegalArgumentException("tile is required");
        }

        return switch (webTileType) {
            case "FloorTile" -> "floor";
            case "WallTile"  -> "wall";
            case "TrapTile"  -> "trap";
            // si un jour vous les autorisez côté core :
            case "EntryTile" -> "entry";
            case "TreasureTile" -> "treasure";
            default -> throw new IllegalArgumentException("Unknown tile type: " + webTileType);
        };
    }
}