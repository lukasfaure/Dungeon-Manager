package fr.communautedelanneau.dungeon.web.dto;

import java.util.List;

public record StatusDto(
    int budget,
    int level,
    int waiting,
    boolean empty,
    boolean editing,
    boolean treasureReached,
    List<ActorDto> heroes,
    List<ActorDto> monsters,
    int lastScore,
    int lastHeroesKilled,
    int lastBudgetBonus,
    int totalScore,
    int currentScore
) { }
