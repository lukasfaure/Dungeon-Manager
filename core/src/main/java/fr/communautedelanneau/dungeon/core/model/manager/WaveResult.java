package fr.communautedelanneau.dungeon.core.model.manager;

public record WaveResult(
        int heroesEngaged,
        int heroesKilled,
        boolean treasureReached,
        int explorationPoints  
        
) {}

