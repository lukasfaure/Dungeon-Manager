package fr.communautedelanneau.dungeon.core.factory;

import fr.communautedelanneau.dungeon.core.factory.hero.AragornCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.GandalfCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.GimliCreator;
import fr.communautedelanneau.dungeon.core.factory.hero.HeroCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.DefaultMonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.monster.MonsterCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.DefaultTileCreator;
import fr.communautedelanneau.dungeon.core.factory.tile.TileCreator;

/**
 * Registre centralisé de toutes les factories.
 * Permet l'injection de dépendances.
 */
public final class FactoryRegistry {
    private final TileCreator tileCreator;
    private final MonsterCreator monsterCreator;
    private final HeroCreator aragornCreator;
    private final HeroCreator gimliCreator;
    private final HeroCreator gandalfCreator;

    public FactoryRegistry() {
        this.tileCreator = new DefaultTileCreator();
        this.monsterCreator = new DefaultMonsterCreator();
        this.aragornCreator = new AragornCreator();
        this.gimliCreator = new GimliCreator();
        this.gandalfCreator = new GandalfCreator();
    }

    public FactoryRegistry(
            TileCreator tileCreator,
            MonsterCreator monsterCreator,
            HeroCreator aragornCreator,
            HeroCreator gimliCreator,
            HeroCreator gandalfCreator) {
        this.tileCreator = tileCreator;
        this.monsterCreator = monsterCreator;
        this.aragornCreator = aragornCreator;
        this.gimliCreator = gimliCreator;
        this.gandalfCreator = gandalfCreator;
    }

    public TileCreator getTileCreator() {
        return tileCreator;
    }

    public MonsterCreator getMonsterCreator() {
        return monsterCreator;
    }

    public HeroCreator getAragornCreator() {
        return aragornCreator;
    }

    public HeroCreator getGimliCreator() {
        return gimliCreator;
    }

    public HeroCreator getGandalfCreator() {
        return gandalfCreator;
    }
}
