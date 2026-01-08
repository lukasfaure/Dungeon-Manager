package fr.communautedelanneau.dungeon.core.persistence.dto;

import java.util.ArrayList;
import java.util.List;

import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;
import fr.communautedelanneau.dungeon.core.factory.monster.DefaultMonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.tile.EntryTile;
import fr.communautedelanneau.dungeon.core.model.tile.FloorTile;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;
import fr.communautedelanneau.dungeon.core.model.tile.TreasureTile;
import fr.communautedelanneau.dungeon.core.model.tile.WallTile;

public class DungeonMapper {


    // Sauvegarde du donjon
    public DungeonSaveDto toDto(Dungeon dungeon) {
        Grid grid = dungeon.grid();
        

        List<CellSaveDto> cellDtos = new ArrayList<>();
        for (int y = 0; y < grid.height(); y++) {
            for (int x = 0; x < grid.width(); x++) {
                Cell cell = grid.cellAt(new Position(x, y));
                Monster monster = cell.getMonsters();
                MonsterSaveDto monsterDto = null;
                if (monster != null) {
                    monsterDto = new MonsterSaveDto(monster.type(),monster.getPortee(),monster.getCost(), monster.getHp());
                }

                cellDtos.add(new CellSaveDto(x, y, tileToDto(cell.getTile()), monsterDto));
            }
        }

        return new DungeonSaveDto(
                grid.width(),
                grid.height(),
                new PositionDto(dungeon.entry().x(), dungeon.entry().y()),
                new PositionDto(dungeon.treasure().x(), dungeon.treasure().y()),
                cellDtos
        );
    }


    // Recréation du donjon
    public Dungeon fromDto(DungeonSaveDto dto) {
        Position entry = new Position(dto.entry.x(), dto.entry.y());
        Position treasure = new Position(dto.treasure.x(), dto.treasure.y());

        Dungeon dungeon = Dungeon.create(dto.width, dto.height, entry, treasure);

        for (CellSaveDto c : dto.cells) {
            Tile tile = dtoToTile(c.tile);
            Position pos = new Position(c.x, c.y);

            dungeon.grid().cellAt(pos).setTile(tile);
            if (c.monster != null) {
                MonsterSaveDto mDto = c.monster;
                MonsterCreator creator = new DefaultMonsterCreator();
                Monster monster = switch (mDto.type) {
                    case "goblin" -> creator.createGoblin();
                    case "nazgul" -> creator.createNazgul();
                    case "urukhai" -> creator.createUrukhai();
                    default -> null;
                };
                dungeon.grid().cellAt(pos).addMonster(monster);
            }
        }

        return dungeon;
    }

    // Sauvegarde Tuile
    private TileSaveDto tileToDto(Tile tile) {
    String type = tile.type();
    int cost = tile.cost(); // On récupère le coût depuis le modèle

    return switch (type) {
        case "FloorTile" -> new FloorTileDto(cost);
        case "WallTile" -> new WallTileDto(cost);
        case "EntryTile" -> new EntryTileDto(cost);
        case "TreasureTile" -> new TreasureTileDto(cost);
        case "TrapTile" -> new TrapTileDto(((TrapTile) tile).damage(), cost);
        default -> throw new IllegalArgumentException("Type inconnu : " + type);
    };
}

    private Tile dtoToTile(TileSaveDto dto) {
        if (dto instanceof TrapTileDto t) return new TrapTile();
        if (dto instanceof WallTileDto t) return new WallTile(); // Le coût est souvent géré en interne par WallTile
        if (dto instanceof FloorTileDto t) return new FloorTile();
        if (dto instanceof EntryTileDto t) return new EntryTile();
        if (dto instanceof TreasureTileDto t) return new TreasureTile();
        throw new IllegalArgumentException("Unknown tile dto: " + dto.getClass());
    }

    public EditorSaveDto editorToDto(DungeonEditorService service) {
    DungeonSaveDto dungeonDto = toDto(service.dungeon());
    int budget = service.budgetManager().remaining();

    return new EditorSaveDto(dungeonDto, budget);
}


public DungeonEditorService dtoToEditorService(EditorSaveDto dto) {
    Dungeon dungeon = fromDto(dto.dungeon);
    BudgetManager bm = new BudgetManager(dto.currentBudget);
    return new DungeonEditorService(dungeon, bm);
}
}