package fr.communautedelanneau.dungeon.core.ai;

import java.util.*;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;

/**
 * Stratégie qui cherche le chemin le moins dangereux (minimise les dégâts),
 * même s'il est plus long que le chemin le plus court.
 */
public final class SafestPathStrategy implements MoveStrategy {

    private static final class PathNode {
        final Position pos;
        final int totalDamage;
        final int steps;
        final PathNode parent;

        PathNode(Position pos, int totalDamage, int steps, PathNode parent) {
            this.pos = pos;
            this.totalDamage = totalDamage;
            this.steps = steps;
            this.parent = parent;
        }
    }

    @Override
    public Position nextMove(Dungeon dungeon, Position from, Position target) {
        if (from == null || target == null || from.equals(target)) {
            return from;
        }

        Grid grid = dungeon.grid();
        
        // On explore tous les chemins possibles et on choisit celui avec le moins de dégâts
        Queue<PathNode> queue = new ArrayDeque<>();
        Map<Position, PathNode> bestPath = new HashMap<>(); // Meilleur chemin vers chaque position
        
        queue.add(new PathNode(from, 0, 0, null));
        bestPath.put(from, new PathNode(from, 0, 0, null));

        while (!queue.isEmpty()) {
            PathNode current = queue.poll();
            
            // Si on a atteint la cible, on continue quand même pour trouver tous les chemins
            if (current.pos.equals(target)) {
                continue;
            }

            // Vérifier si on a déjà un meilleur chemin vers cette position
            PathNode knownBest = bestPath.get(current.pos);
            if (knownBest != null && knownBest.totalDamage < current.totalDamage) {
                continue; // On a déjà un meilleur chemin
            }

            for (Position neighbor : getNeighbors(current.pos)) {
                if (!grid.isInside(neighbor)) continue;
                
                Cell cell = grid.cellAt(neighbor);
                if (cell == null || !cell.getTile().isWalkable()) continue;

                // Calculer les dégâts de cette case
                int damage = calculateDamage(cell, grid, neighbor);
                int newTotalDamage = current.totalDamage + damage;
                int newSteps = current.steps + 1;

                PathNode existing = bestPath.get(neighbor);
                
                // On garde le chemin avec le moins de dégâts (ou égal mais moins de steps)
                if (existing == null || 
                    newTotalDamage < existing.totalDamage ||
                    (newTotalDamage == existing.totalDamage && newSteps < existing.steps)) {
                    
                    PathNode newNode = new PathNode(neighbor, newTotalDamage, newSteps, current);
                    bestPath.put(neighbor, newNode);
                    queue.add(newNode);
                }
            }
        }

        // Si aucun chemin n'a été trouvé
        PathNode targetNode = bestPath.get(target);
        if (targetNode == null) {
            return fallbackMove(from, grid);
        }

        // Remonter le chemin pour trouver le premier pas
        PathNode step = targetNode;
        while (step.parent != null && !step.parent.pos.equals(from)) {
            step = step.parent;
        }

        return step.pos;
    }

    /**
     * Calcule les dégâts prévus en entrant sur une case.
     */
    private int calculateDamage(Cell cell, Grid grid, Position pos) {
        int damage = 0;
        
        // Dégâts des pièges
        if (cell.getTile() instanceof TrapTile trap) {
            damage += trap.damage();
        }
        
        // Dégâts potentiels des monstres à portée
        damage += calculateMonsterThreat(grid, pos);
        
        return damage;
    }

    /**
     * Calcule la menace des monstres à portée.
     */
    private int calculateMonsterThreat(Grid grid, Position pos) {
        int threat = 0;
        int height = grid.height();
        int width = grid.width();
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position monsterPos = new Position(x, y);
                Cell cell = grid.cellAt(monsterPos);
                if (cell == null || cell.getMonsters() == null) continue;
                
                int range = cell.getMonsters().getPortee();
                int distance = Math.abs(pos.x() - x) + Math.abs(pos.y() - y);
                
                if (distance <= range) {
                    // Plus le monstre est proche, plus la menace est grande
                    threat += (range - distance + 1) * 10;
                }
            }
        }
        
        return threat;
    }

    /**
     * Mouvement de repli si aucun chemin n'est trouvé.
     */
    private Position fallbackMove(Position from, Grid grid) {
        // Essayer de se rapprocher de la cible en évitant les dangers
        Position best = from;
        int bestThreat = Integer.MAX_VALUE;
        
        for (Position neighbor : getNeighbors(from)) {
            if (!grid.isInside(neighbor)) continue;
            Cell cell = grid.cellAt(neighbor);
            if (cell == null || !cell.getTile().isWalkable()) continue;
            
            int threat = calculateMonsterThreat(grid, neighbor);
            if (cell.getTile() instanceof TrapTile trap) {
                threat += trap.damage();
            }
            
            if (threat < bestThreat) {
                bestThreat = threat;
                best = neighbor;
            }
        }
        
        return best;
    }

    private Position[] getNeighbors(Position p) {
        return new Position[] {
            new Position(p.x() + 1, p.y()),
            new Position(p.x() - 1, p.y()),
            new Position(p.x(), p.y() + 1),
            new Position(p.x(), p.y() - 1)
        };
    }
}
