package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class StartCommand implements Command {
    @Override
    public void execute() {
        GameFacade.getInstance().waveEditor().startNewWave();
    }

    @Override
    public boolean isMutating() {
        return true; 
    }
}