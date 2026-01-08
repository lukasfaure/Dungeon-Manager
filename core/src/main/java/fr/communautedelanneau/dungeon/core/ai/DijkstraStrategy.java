package fr.communautedelanneau.dungeon.core.ai;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.tile.Tile;
import fr.communautedelanneau.dungeon.core.model.tile.TrapTile;

/**
 * Dijkstra: minimise un coût cumulé (danger) jusqu'à la cible.
 * Renvoie uniquement le prochain déplacement (comme BfsStrategy).
 */
public final class DijkstraStrategy implements MoveStrategy {

    @Override
    public Position nextMove(Dungeon dungeon, Position from, Position target) {
        if (dungeon == null || from == null || target == null) return from;
        if (from.equals(target)) return from;

        Grid grid = dungeon.grid();
        if (!grid.isInside(from) || !grid.isInside(target)) return from;

        Map<Position, Integer> dist = new HashMap<>();
        Map<Position, Position> parent = new HashMap<>();
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.cost));

        dist.put(from, 0);
        parent.put(from, null);
        pq.add(new Node(from, 0));

        while (!pq.isEmpty()) {
            Node cur = pq.poll();

            // Skip outdated queue entries
            if (cur.cost != dist.getOrDefault(cur.pos, Integer.MAX_VALUE)) continue;

            if (cur.pos.equals(target)) break;

            for (Position n : neighbors4(cur.pos)) {
                if (!grid.isInside(n)) continue;

                Cell cell = grid.cellAt(n);
                Tile tile = cell.getTile();
                if (tile == null || !tile.isWalkable()) continue;

                int nd = cur.cost + stepCost(tile);
                if (nd < dist.getOrDefault(n, Integer.MAX_VALUE)) {
                    dist.put(n, nd);
                    parent.put(n, cur.pos);
                    pq.add(new Node(n, nd));
                }
            }
        }

        // Aucun chemin
        if (!parent.containsKey(target)) return from;

        // Remonter depuis target jusqu'au voisin direct de from -> prochain pas
        Position step = target;
        Position prev = parent.get(step);

        while (prev != null && !prev.equals(from)) {
            step = prev;
            prev = parent.get(step);
        }

        return (prev == null) ? from : step;
    }

    /**
     * Coût d'entrer sur une tile.
     * V1: 1 par déplacement + dégâts des pièges.
     */
    private int stepCost(Tile tile) {
        if (tile instanceof TrapTile trap) {
            // si chez toi c'est getDamage(): return 1 + trap.getDamage();
            return 1 + trap.damage();
        }
        return 1;
    }

    private Position[] neighbors4(Position p) {
        return new Position[] {
                new Position(p.x() + 1, p.y()),
                new Position(p.x() - 1, p.y()),
                new Position(p.x(), p.y() + 1),
                new Position(p.x(), p.y() - 1)
        };
    }

    private static final class Node {
        final Position pos;
        final int cost;

        Node(Position pos, int cost) {
            this.pos = pos;
            this.cost = cost;
        }
    }
}
