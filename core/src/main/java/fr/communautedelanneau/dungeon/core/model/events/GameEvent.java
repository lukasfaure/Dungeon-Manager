package fr.communautedelanneau.dungeon.core.model.events;

/**
 * Événement de jeu générique.
 * Les sous-classes représentent des événements spécifiques.
 */
public abstract class GameEvent {
    private final long timestamp;

    protected GameEvent() {
        this.timestamp = System.currentTimeMillis();
    }

    public long getTimestamp() {
        return timestamp;
    }
}
