package fr.communautedelanneau.dungeon.core.model;

import java.util.Objects;

public final class Position {
    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true; // Même adresse mémoire
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return x == position.x && y == position.y; // Comparaison des valeurs
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y); // Génère un identifiant basé sur x et y
    }


    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }

    public int x(){ return x;}
    public int y(){ return y;}
}