package fr.communautedelanneau.dungeon.core.app;

import java.util.ArrayList;
import java.util.List;

/**
 * Gère l'état du jeu (phase, observateurs).
 * Respecte SRP : une seule responsabilité.
 */
public final class GameState {
    private GamePhase phase = GamePhase.EDITING;
    private final List<GameObserver> observers = new ArrayList<>();

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public boolean canEdit() {
        return phase == GamePhase.EDITING;
    }

    public void addObserver(GameObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    public void notifyWaveStarted() {
        for (GameObserver observer : observers) {
            observer.onWaveStarted();
        }
    }

    public void notifyWaveEnded(fr.communautedelanneau.dungeon.core.score.WaveSummary summary) {
        for (GameObserver observer : observers) {
            observer.onWaveEnded(summary);
        }
    }

    public void notifyTurnPlayed() {
        for (GameObserver observer : observers) {
            observer.onTurnPlayed();
        }
    }

    public void notifyGameStateChanged() {
        for (GameObserver observer : observers) {
            observer.onGameStateChanged();
        }
    }
}
