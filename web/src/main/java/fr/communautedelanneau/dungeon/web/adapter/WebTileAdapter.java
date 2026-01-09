package fr.communautedelanneau.dungeon.web.adapter;

import fr.communautedelanneau.dungeon.core.model.tile.TileType;

public final class WebTileAdapter {

    private WebTileAdapter() {}

    /** Convertit les types UI ("WallTile") vers les ids attendus par le core ("wall"). */
    public static String toCoreTileId(String webTileType) {
        if (webTileType == null || webTileType.isBlank()) {
            throw new IllegalArgumentException("tile is required");
        }
        return TileType.fromWebId(webTileType).coreId();
    }
}
