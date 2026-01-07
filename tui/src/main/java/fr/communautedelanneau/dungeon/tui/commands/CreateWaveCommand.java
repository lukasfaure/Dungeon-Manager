package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;

public class CreateWaveCommand implements Command {
    private final String type; // "aragorn", "gimli", "gandalf" ou "create"

    public CreateWaveCommand(String type) {
        this.type = type;
    }

    public static Command from(String[] parts) {
        if (parts.length < 2) {
            return () -> System.out.println("Usage: wave <hero_type|create>");
        }
        return new CreateWaveCommand(parts[1]);
    }

    @Override
    public void execute() {
        GameFacade facade = GameFacade.getInstance();
        if (type.equalsIgnoreCase("create")) {
            facade.waveEditor().createWave();
        } else {
            facade.waveEditor().addHero(type);
        }
    }

    @Override
    public boolean isMutating() {
        return true;
    }
}