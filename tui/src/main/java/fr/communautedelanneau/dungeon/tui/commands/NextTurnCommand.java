package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class NextTurnCommand implements Command {
    
    @Override
    public void execute() {
        GameFacade.getInstance().waveEditor().playNextTurn();
        int waiting = GameFacade.getInstance().waveEditor().getWaveManager().getWaitingQueueSize();
        System.out.println("Tour simulé. Nombre d'héros en attente : " + waiting);
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}