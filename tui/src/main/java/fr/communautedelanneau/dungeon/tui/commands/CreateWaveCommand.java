package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class CreateWaveCommand implements Command {
    private final String argument;

    public CreateWaveCommand(String argument) {
        this.argument = argument;
    }

    public static Command from(String[] parts) {
        if (parts.length < 2) {
            return () -> System.out.println("Usage: wave <niveau(int)> ou wave create");
        }
        return new CreateWaveCommand(parts[1]);
    }

    @Override
    public void execute() {
        GameFacade facade = GameFacade.getInstance();
        if (argument.equalsIgnoreCase("create")) {
            facade.waveEditor().createWave();
        } else {
            try {
                int level = Integer.parseInt(argument);
                facade.waveEditor().prepareLevelWave(level);
            } catch (NumberFormatException e) {
                System.out.println("ERREUR : 'wave' attend un nombre pour le niveau ou 'create'.");
            }
        }
    }

    @Override
    public boolean isMutating() { 
        return true; 
    }
    
}