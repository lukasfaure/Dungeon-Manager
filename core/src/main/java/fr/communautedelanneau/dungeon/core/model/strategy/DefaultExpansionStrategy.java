package fr.communautedelanneau.dungeon.core.model.strategy;

public class DefaultExpansionStrategy implements ExpansionStrategy {
    @Override
    public int getCost() { 
        return 120; 
    } // Coût 120

    @Override
    public int getSize(int currentSize) { 
        return currentSize + 2; 
    }

    @Override
    public int getReducedSize(int currentSize) { 
        return currentSize - 2;
    }

}
