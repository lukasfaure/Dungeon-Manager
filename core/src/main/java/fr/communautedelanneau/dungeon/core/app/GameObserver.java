package fr.communautedelanneau.dungeon.core.app;

import fr.communautedelanneau.dungeon.core.score.WaveSummary;

public interface GameObserver {
    void onWaveStarted();

    void onWaveEnded(WaveSummary summary);

    void onTurnPlayed();

    void onGameStateChanged();
}
