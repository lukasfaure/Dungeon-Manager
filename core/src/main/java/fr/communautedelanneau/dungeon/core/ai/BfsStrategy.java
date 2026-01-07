package fr.communautedelanneau.dungeon.core.ai;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;

public final class BfsStrategy implements MoveStrategy {

    @Override
    public Position nextMove(Dungeon dungeon, Position from, Position target) {
        // Sécurité : si on est déjà arrivé ou si la cible est invalide
        if (from == null || target == null || from.equals(target)) {
            return from;
        }

        Grid grid = dungeon.grid();
        
        Queue<Position> queue = new ArrayDeque<>();
        // Parent sert à la fois de traceur de chemin et de set "visité"
        Map<Position, Position> parent = new HashMap<>();

        queue.add(from);
        parent.put(from, null);

        boolean found = false;
        while (!queue.isEmpty()) {
            Position cur = queue.poll(); // poll() est plus sûr que removeFirst()
            
            if (cur.equals(target)) {
                found = true;
                break;
            }

            for (Position n : getNeighbors(cur)) {
                // 1. Vérifier si hors grille ou déjà visité
                if (!grid.isInside(n) || parent.containsKey(n)) {
                    continue;
                }

                // 2. Vérifier si la cellule est franchissable
                Cell c = grid.cellAt(n);
                if (c == null || !c.getTile().isWalkable()) {
                    continue;
                }

                parent.put(n, cur);
                queue.add(n);
            }
        }

        // Si aucun chemin n'a été trouvé
        if (!found) {
            return from;
        }

        // Remonter le chemin de la cible vers le départ pour trouver le premier pas
        Position step = target;
        while (parent.get(step) != null && !parent.get(step).equals(from)) {
            step = parent.get(step);
        }

        return step;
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