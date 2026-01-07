package fr.communautedelanneau.dungeon.core.model.manager;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Occupant;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.hero.Hero;
import fr.communautedelanneau.dungeon.core.model.monster.Monster;
import java.util.List;

public class CombatManager {
    private final Dungeon dungeon;

    public CombatManager(Dungeon dungeon) {
        this.dungeon = dungeon;
    }
    /*
    les monstres attaquent !!!
    */
    public void handleMonstersTurn() {
        Grid grid = dungeon.grid();
        for (int y = 0; y < grid.height(); y++) {
            for (int x = 0; x < grid.width(); x++) {
                Position monsterPos = new Position(x, y);
                List<Monster> monsters = grid.cellAt(monsterPos).getMonsters(); //on recupere le monstre
                
                for (Monster m : monsters) {
                    executeMonsterAttack(m, monsterPos); //on attaque
                }
            }
        }
    }

    private void executeMonsterAttack(Monster m, Position mPos) {
        int r = m.getPortee(); //l'attaque dépend de portee du monstre
        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                Position target = new Position(mPos.x() + dx, mPos.y() + dy);
                if (dungeon.grid().isInside(target)) {
                    Cell targetCell = dungeon.grid().cellAt(target);
                    Occupant occ = targetCell.getOccupant();
                    if (occ instanceof Hero hero) {
                        hero.applyDamage(m.attack()); //on fait appel à la méthode applyDamage
                        if (hero.isDead()) {
                            targetCell.setOccupant(null); //on met à jour le cell si le hero meurt
                        }
                    }
                }
            }
        }
    }
    
    /*
    l'héro attaque !!!
    */
    public void handleHeroAttack(Hero hero) {
        Position hPos = findHeroPosition(hero);
        if (hPos == null) return;
        Cell cell = dungeon.grid().cellAt(hPos);
        for (Monster m : List.copyOf(cell.getMonsters())) {
            m.applyDamage(hero.attack());
            if (m.isDead()) {
                cell.removeMonster(m); //on retire le monstre mort du cell
            }
        }
    }

    private Position findHeroPosition(Hero h) {
        Grid g = dungeon.grid();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < g.width(); x++) {
                Position p = new Position(x, y);
                if (g.cellAt(p).getOccupant() == h) return p;
            }
        }
        return null;
    }
}