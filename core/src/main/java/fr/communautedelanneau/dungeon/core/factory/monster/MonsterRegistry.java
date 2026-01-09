package fr.communautedelanneau.dungeon.core.factory.monster;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import fr.communautedelanneau.dungeon.core.model.monster.MonsterType;

public final class MonsterRegistry {
    private final Map<String, Supplier<Monster>> monsters = new HashMap<>();

    public MonsterRegistry(MonsterCreator creator) {
        register(MonsterType.GOBLIN, creator::createGoblin);
        register(MonsterType.NAZGUL, creator::createNazgul);
        register(MonsterType.URUKHAI, creator::createUrukhai);
    }

    public void register(MonsterType type, Supplier<Monster> factory) {
        register(type.id(), factory);
    }

    public void register(String name, Supplier<Monster> factory) {
        if (name == null || factory == null) {
            throw new IllegalArgumentException("Monster registry entry cannot be null.");
        }
        monsters.put(normalizeKey(name), factory);
    }

    public Monster create(String name) {
        Supplier<Monster> factory = monsters.get(normalizeKey(name));
        if (factory == null) {
            throw new IllegalArgumentException("Type de monstre inconnu : " + name);
        }
        return factory.get();
    }

    public boolean has(String name) {
        return monsters.containsKey(normalizeKey(name));
    }

    public static String normalizeKey(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }
}
