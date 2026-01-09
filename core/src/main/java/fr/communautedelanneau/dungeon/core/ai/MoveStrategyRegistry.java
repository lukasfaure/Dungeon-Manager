package fr.communautedelanneau.dungeon.core.ai;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class MoveStrategyRegistry {
    private final Map<String, Supplier<MoveStrategy>> strategies = new HashMap<>();

    public MoveStrategyRegistry() {
        register("bfs", BfsStrategy::new);
        register("dijkstra", DijkstraStrategy::new);
        register("safest", SafestPathStrategy::new);
    }

    public void register(String name, Supplier<MoveStrategy> factory) {
        if (name == null || factory == null) {
            throw new IllegalArgumentException("Strategy registry entry cannot be null.");
        }
        strategies.put(normalizeKey(name), factory);
    }

    public MoveStrategy create(String name) {
        Supplier<MoveStrategy> factory = strategies.get(normalizeKey(name));
        if (factory == null) {
            throw new IllegalArgumentException("Stratégie inconnue : " + name);
        }
        return factory.get();
    }

    public boolean has(String name) {
        return strategies.containsKey(normalizeKey(name));
    }

    public List<String> names() {
        List<String> names = new ArrayList<>(strategies.keySet());
        names.sort(String::compareTo);
        return names;
    }

    public static String normalizeKey(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }
}
