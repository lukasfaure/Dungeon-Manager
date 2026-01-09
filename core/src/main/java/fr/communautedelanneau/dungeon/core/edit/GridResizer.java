package fr.communautedelanneau.dungeon.core.edit;

import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.strategy.ExpansionStrategy;

public final class GridResizer {
    private final ExpansionStrategy expansionStrategy;

    public GridResizer(ExpansionStrategy expansionStrategy) {
        this.expansionStrategy = expansionStrategy;
    }

    public void resize(Dungeon dungeon, int newSize) {
        dungeon.updateGrid(new Grid(newSize, newSize));
    }

    public int getExpansionCost() {
        return expansionStrategy.getCost();
    }

    public int getExpandedSize(int currentSize) {
        return expansionStrategy.getSize(currentSize);
    }

    public int getReducedSize(int currentSize) {
        return expansionStrategy.getReducedSize(currentSize);
    }
}
