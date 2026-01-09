package fr.communautedelanneau.dungeon.core.ai;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

import fr.communautedelanneau.dungeon.core.model.Cell;
import fr.communautedelanneau.dungeon.core.model.Dungeon;
import fr.communautedelanneau.dungeon.core.model.Grid;
import fr.communautedelanneau.dungeon.core.model.Position;
import fr.communautedelanneau.dungeon.core.model.tile.TileType;

public final class DijkstraStrategy implements MoveStrategy {

    private static final class Node implements Comparable<Node> {
        private final Position pos;
        private final int cost;

        private Node(Position pos, int cost) {
            this.pos = pos;
            this.cost = cost;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.cost, other.cost);
        }
    }

    @Override
    public Position nextMove(Dungeon dungeon, Position from, Position target) {
        if (from == null || target == null || from.equals(target)) {
            return from;
        }

        Grid grid = dungeon.grid();
        PriorityQueue<Node> queue = new PriorityQueue<>();
        Map<Position, Integer> dist = new HashMap<>();
        Map<Position, Position> parent = new HashMap<>();

        dist.put(from, 0);
        parent.put(from, null);
        queue.add(new Node(from, 0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            if (current.pos.equals(target)) break;
            Integer bestKnown = dist.get(current.pos);
            if (bestKnown == null || current.cost != bestKnown) continue;

            for (Position n : getNeighbors(current.pos)) {
                if (!grid.isInside(n)) continue;
                Cell c = grid.cellAt(n);
                if (c == null || !c.getTile().isWalkable()) continue;

                int nextCost = current.cost + stepCost(grid, n, c);
                Integer best = dist.get(n);
                if (best == null || nextCost < best) {
                    dist.put(n, nextCost);
                    parent.put(n, current.pos);
                    queue.add(new Node(n, nextCost));
                }
            }
        }

        if (!parent.containsKey(target)) {
            return fallbackStep(from, dist, grid);
        }

        Position step = target;
        while (parent.get(step) != null && !parent.get(step).equals(from)) {
            step = parent.get(step);
        }

        return step;
    }

    private Position fallbackStep(Position from, Map<Position, Integer> dist, Grid grid) {
        Position best = from;
        int bestCost = Integer.MAX_VALUE;
        for (Position n : getNeighbors(from)) {
            if (!grid.isInside(n)) continue;
            Integer cost = dist.get(n);
            if (cost == null) continue;
            if (cost < bestCost) {
                bestCost = cost;
                best = n;
            }
        }
        return best;
    }

    private int stepCost(Grid grid, Position pos, Cell cell) {
        TileType type = TileType.fromTile(cell.getTile());
        int cost = 1;
        if (type == TileType.TRAP) cost += 8;
        if (type == TileType.TREASURE || type == TileType.ENTRY) cost += 0;

        if (cell.getMonsters() != null) {
            cost += 80;
        } else {
            cost += monsterThreatPenalty(grid, pos);
        }
        return cost;
    }

    private int monsterThreatPenalty(Grid grid, Position pos) {
        int penalty = 0;
        int height = grid.height();
        int width = grid.width();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position p = new Position(x, y);
                Cell c = grid.cellAt(p);
                if (c == null || c.getMonsters() == null) continue;
                int range = c.getMonsters().getPortee();
                int dist = Math.abs(pos.x() - x) + Math.abs(pos.y() - y);
                if (dist <= range) {
                    penalty += 20 + (range - dist) * 8;
                }
            }
        }
        return penalty;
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
