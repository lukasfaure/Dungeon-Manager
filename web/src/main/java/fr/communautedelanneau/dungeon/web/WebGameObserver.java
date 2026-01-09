package fr.communautedelanneau.dungeon.web;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import fr.communautedelanneau.dungeon.core.app.GameObserver;
import fr.communautedelanneau.dungeon.core.model.events.GameEvent;
import fr.communautedelanneau.dungeon.core.score.WaveSummary;

/**
 * Observer pour l'interface Web qui collecte les événements de jeu.
 * Les événements sont envoyés aux clients via Server-Sent Events.
 */
public final class WebGameObserver implements GameObserver {
    private final BlockingQueue<GameEvent> eventQueue = new LinkedBlockingQueue<>();
    private WaveSummary lastWaveSummary;

    @Override
    public void onWaveStarted() {
        eventQueue.offer(new WaveStartedEvent());
    }

    @Override
    public void onWaveEnded(WaveSummary summary) {
        this.lastWaveSummary = summary;
        eventQueue.offer(new WaveEndedEvent(summary));
    }

    @Override
    public void onTurnPlayed() {
        eventQueue.offer(new TurnPlayedEvent());
    }

    @Override
    public void onGameStateChanged() {
        eventQueue.offer(new GameStateChangedEvent());
    }

    /**
     * Récupère le prochain événement, bloquant jusqu'à ce qu'un événement soit disponible.
     * @return Le prochain événement, ou null si interrompu
     */
    public GameEvent takeEvent() throws InterruptedException {
        return eventQueue.take();
    }

    /**
     * Récupère le prochain événement sans bloquer.
     * @return Le prochain événement, ou null si aucun n'est disponible
     */
    public GameEvent pollEvent() {
        return eventQueue.poll();
    }

    /**
     * Récupère le dernier résumé de vague.
     * @return Le dernier résumé, ou null
     */
    public WaveSummary getLastWaveSummary() {
        return lastWaveSummary;
    }

    // Classes d'événements internes pour la sérialisation
    public static final class WaveStartedEvent extends GameEvent {
        public String getType() { return "wave_started"; }
    }

    public static final class WaveEndedEvent extends GameEvent {
        private final WaveSummary summary;

        public WaveEndedEvent(WaveSummary summary) {
            this.summary = summary;
        }

        public String getType() { return "wave_ended"; }
        public WaveSummary getSummary() { return summary; }
    }

    public static final class TurnPlayedEvent extends GameEvent {
        public String getType() { return "turn_played"; }
    }

    public static final class GameStateChangedEvent extends GameEvent {
        public String getType() { return "game_state_changed"; }
    }
}
