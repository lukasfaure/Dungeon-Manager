package fr.communautedelanneau.dungeon.core.model.monster;

import java.util.HashMap;
import java.util.Map;

import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;

public enum MonsterType {
    GOBLIN("goblin", 'G'),
    NAZGUL("nazgul", 'N'),
    URUKHAI("urukhai", 'U');

    private static final Map<String, MonsterType> BY_ID = new HashMap<>();

    static {
        for (MonsterType type : values()) {
            BY_ID.put(normalize(type.id), type);
        }
    }

    private final String id;
    private final char symbol;

    MonsterType(String id, char symbol) {
        this.id = id;
        this.symbol = symbol;
    }

    public String id() {
        return id;
    }

    public char symbol() {
        return symbol;
    }

    public Monster create(MonsterCreator creator) {
        return switch (this) {
            case GOBLIN -> creator.createGoblin();
            case NAZGUL -> creator.createNazgul();
            case URUKHAI -> creator.createUrukhai();
        };
    }

    public static MonsterType fromId(String id) {
        MonsterType type = BY_ID.get(normalize(id));
        if (type == null) {
            throw new IllegalArgumentException("Unknown monster id: " + id);
        }
        return type;
    }

    public static MonsterType tryFromId(String id) {
        return BY_ID.get(normalize(id));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}
