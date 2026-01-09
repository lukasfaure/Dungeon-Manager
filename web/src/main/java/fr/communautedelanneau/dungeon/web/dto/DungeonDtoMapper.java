package fr.communautedelanneau.dungeon.web.dto;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.web.render.WebSymbolMapper;

public final class DungeonDtoMapper {

    private DungeonDtoMapper() {}

    public static DungeonDto toDto(Dungeon dungeon) {
        Grid grid = dungeon.grid();

        int w = grid.width();
        int h = grid.height();

        String[] rows = new String[h];

        for (int y = 0; y < h; y++) {
            StringBuilder sb = new StringBuilder(w);
            for (int x = 0; x < w; x++) {
                Cell cell = grid.cellAt(new Position(x, y));
                sb.append(WebSymbolMapper.symbolOf(cell));
            }
            rows[y] = sb.toString();
        }

        Position entry = dungeon.entry();       
        Position treasure = dungeon.treasure(); 

        return new DungeonDto(
                w,
                h,
                new PositionDto(entry.x(), entry.y()),
                new PositionDto(treasure.x(), treasure.y()),
                rows
        );
    }


}