package fr.communautedelanneau.dungeon.core.edit;

import java.util.ArrayList;
import java.util.List;

import fr.communautedelanneau.dungeon.core.ai.MoveStrategy;
import fr.communautedelanneau.dungeon.core.ai.MoveStrategyRegistry;
import fr.communautedelanneau.dungeon.core.factory.hero.HeroCreator;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;

/**
 * Service responsable de la préparation des vagues.
 * Respecte SRP : préparation uniquement.
 */
public final class WavePreparationService {
    private final Dungeon dungeon;
    private final MoveStrategyRegistry strategyRegistry;
    private final HeroCreator aragornCreator;
    private final HeroCreator gimliCreator;
    private final HeroCreator gandalfCreator;
    private final List<Hero> currentWave = new ArrayList<>();
    private int currentLevel = 1;
    private String strategyName = "bfs";

    public WavePreparationService(
            Dungeon dungeon,
            MoveStrategyRegistry strategyRegistry,
            HeroCreator aragornCreator,
            HeroCreator gimliCreator,
            HeroCreator gandalfCreator) {
        this.dungeon = dungeon;
        this.strategyRegistry = strategyRegistry;
        this.aragornCreator = aragornCreator;
        this.gimliCreator = gimliCreator;
        this.gandalfCreator = gandalfCreator;
    }

    public EditResult setStrategy(String name) {
        if (name == null) return new EditResult("Stratégie invalide.", false);
        String normalized = MoveStrategyRegistry.normalizeKey(name);
        if (!strategyRegistry.has(normalized)) {
            return new EditResult("Stratégie inconnue.", false);
        }
        this.strategyName = normalized;
        return new EditResult("Stratégie changée: " + normalized.toUpperCase(), true);
    }

    public String getStrategyName() {
        return strategyName;
    }

    public MoveStrategy getCurrentStrategy() {
        return strategyRegistry.create(strategyName);
    }

    public List<String> getAvailableStrategies() {
        return strategyRegistry.names();
    }

    public boolean prepareLevelWave(int level) {
        if (level <= 0) {
            return false;
        }
        currentWave.clear();
        for (int i = 0; i < level; i++) {
            currentWave.add(aragornCreator.createHero());
            currentWave.add(gimliCreator.createHero());
            currentWave.add(gandalfCreator.createHero());
        }
        return true;
    }

    public List<Hero> getCurrentWave() {
        return new ArrayList<>(currentWave);
    }

    public void clearCurrentWave() {
        currentWave.clear();
    }

    public int getCurrentLevel() {
        return currentLevel - 1;
    }

    public void setCurrentLevel(int level) {
        if (level < 0) level = 0;
        this.currentLevel = level + 1;
    }

    public void incrementLevel() {
        currentLevel++;
    }
}
