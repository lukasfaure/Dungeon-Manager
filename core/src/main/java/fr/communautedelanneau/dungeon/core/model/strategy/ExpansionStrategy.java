package fr.communautedelanneau.dungeon.core.model.strategy;

public interface ExpansionStrategy {
    int getCost();
    int getSize(int currentSize);
    int getReducedSize(int currentSize);
}