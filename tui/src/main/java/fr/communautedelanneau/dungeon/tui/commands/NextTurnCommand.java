package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class NextTurnCommand implements Command {
    
    @Override
    public void execute() {
        var facade = GameFacade.getInstance();
        facade.waveEditor().playNextTurn();
        facade.waveEditor().checkAndProgress();
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}