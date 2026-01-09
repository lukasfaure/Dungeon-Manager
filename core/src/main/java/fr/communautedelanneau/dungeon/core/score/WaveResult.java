package fr.communautedelanneau.dungeon.core.score;

public record WaveResult(
        int heroesEngaged,
        int heroesKilled,
        boolean treasureReached,
        int explorationPoints  
        
) {}

