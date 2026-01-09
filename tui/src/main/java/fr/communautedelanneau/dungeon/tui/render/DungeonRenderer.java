package fr.communautedelanneau.dungeon.tui.render;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;

public final class DungeonRenderer {

    private DungeonRenderer() {}

    private static final int DUNGEON_SIZE = 32;

    public static void render(Dungeon dungeon, int remainingBudget) {
        Grid grid = dungeon.grid();

        // Convention projet : grille fixe 32x32
        //if (grid.width() != DUNGEON_SIZE || grid.height() != DUNGEON_SIZE) {
            //System.out.println(Ansi.RED+"[WARNING] Dungeon size is " + grid.width() + "x" + grid.height() + ", expected 32x32."+Ansi.RESET);
        //}

        System.out.println();
        System.out.println("Dungeon Manager — TUI");
        System.out.println("Budget: " + remainingBudget);
        System.out.println();
        System.out.print(SymbolMapper.legend());
        System.out.println();

        
        int w = Math.min(grid.width(), DUNGEON_SIZE);
        int h = Math.min(grid.height(), DUNGEON_SIZE);

        // Axe X (2 lignes : dizaines puis unités)
        // Axe X (indices colonnes)
        final int CELL_W = 3;

        // Axe X (indices colonnes) : "  0  1  2 ...  9 10 11 ... 31"
        System.out.print("    "); // marge pour Y + séparateur
        for (int x = 0; x < w; x++) {
            System.out.printf("%" + CELL_W + "d", x);
        }
        System.out.println();

        // Grille + axe Y
        for (int y = 0; y < h; y++) {
            System.out.printf("%2d |", y);
            for (int x = 0; x < w; x++) {
                Cell cell = grid.cellAt(new Position(x, y));
                System.out.printf("%-" + CELL_W + "s", SymbolMapper.symbolOf(cell));
            }
            System.out.println();
        }
    }
}