package fr.communautedelanneau.dungeon.tui.render;

import fr.communautedelanneau.dungeon.model.Cell;
import fr.communautedelanneau.dungeon.model.Dungeon;
import fr.communautedelanneau.dungeon.model.Grid;
import fr.communautedelanneau.dungeon.model.Position;

public final class DungeonRenderer {

    private DungeonRenderer() {}

    public static void render(Dungeon dungeon, int remainingBudget) {
        Grid grid = dungeon.grid();

        System.out.println();
        System.out.println("Dungeon Manager — TUI");
        System.out.println("Budget: " + remainingBudget);
        System.out.println();
        System.out.print(SymbolMapper.legend());
        System.out.println();

        int w = grid.width();
        int h = grid.height();

        // Axe X
        System.out.print("   ");
        for (int x = 0; x < w; x++) System.out.print(x % 10);
        System.out.println();

        // Grille + axe Y
        for (int y = 0; y < h; y++) {
            System.out.printf("%2d ", y);
            for (int x = 0; x < w; x++) {
                Cell cell = grid.cellAt(new Position(x, y));
                System.out.print(SymbolMapper.symbolOf(cell));
            }
            System.out.println();
        }
        System.out.println();
    }
}