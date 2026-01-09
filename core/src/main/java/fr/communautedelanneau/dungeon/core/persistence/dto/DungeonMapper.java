package fr.communautedelanneau.dungeon.core.persistence.dto;

import java.util.ArrayList;
import java.util.List;

import fr.communautedelanneau.dungeon.core.edit.DungeonEditorService;
import fr.communautedelanneau.dungeon.core.factory.monster.DefaultMonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;
import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.monster.MonsterType;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TileType;

public class DungeonMapper {
    private final TileCreator tileCreator;
    private final MonsterCreator monsterCreator;

    public DungeonMapper() {
        this(new DefaultTileCreator(), new DefaultMonsterCreator());
    }

    public DungeonMapper(TileCreator tileCreator, MonsterCreator monsterCreator) {
        this.tileCreator = tileCreator;
        this.monsterCreator = monsterCreator;
    }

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
                    monsterDto = new MonsterSaveDto(monster.type(), monster.getPortee(), monster.getCost(), monster.getHp());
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
                MonsterType type = MonsterType.tryFromId(mDto.type);
                if (type != null) {
                    Monster monster = type.create(monsterCreator);
                    dungeon.grid().cellAt(pos).addMonster(monster);
                }
            }
        }

        return dungeon;
    }

    // Sauvegarde Tuile
    private TileSaveDto tileToDto(Tile tile) {
    TileType type = TileType.fromTile(tile);
    int cost = tile.cost();

    return switch (type) {
        case FLOOR -> new FloorTileDto(cost);
        case WALL -> new WallTileDto(cost);
        case ENTRY -> new EntryTileDto(cost);
        case TREASURE -> new TreasureTileDto(cost);
        case TRAP -> new TrapTileDto(((fr.communautedelanneau.dungeon.core.model.tile.TrapTile) tile).damage(), cost);
    };
}

    private Tile dtoToTile(TileSaveDto dto) {
        if (dto instanceof TrapTileDto t) return tileCreator.createTrap();
        if (dto instanceof WallTileDto t) return tileCreator.createWall();
        if (dto instanceof FloorTileDto t) return tileCreator.createFloor();
        if (dto instanceof EntryTileDto t) return tileCreator.createEntry();
        if (dto instanceof TreasureTileDto t) return tileCreator.createTreasure();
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
