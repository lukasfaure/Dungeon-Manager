package fr.communautedelanneau.dungeon.tui.commands;

import fr.communautedelanneau.dungeon.core.app.GameFacade;
import fr.communautedelanneau.dungeon.core.edit.EditResult;
import fr.communautedelanneau.dungeon.tui.render.Ansi;

public class StrategyCommand implements Command {

    private final GameFacade facade;
    private final String strategyName;

    private StrategyCommand(GameFacade facade, String strategyName) {
        this.facade = facade;
        this.strategyName = strategyName;
    }

    public static Command from(GameFacade facade, String[] parts) {
        if (parts.length == 1) {
            return new StrategyCommand(facade, null);
        }
        if (parts.length == 2) {
            return new StrategyCommand(facade, parts[1]);
        }
        return () -> System.out.println(Ansi.BLUE + "Usage: strategy <name>" + Ansi.RESET);
    }

    @Override
    public void execute() {
        if (strategyName == null) {
            String current = facade.waveEditor().getStrategyName();
            var strategies = facade.waveEditor().getAvailableStrategies();
            System.out.println(Ansi.CYAN + "Current strategy: " + Ansi.RESET + current);
            if (strategies.isEmpty()) {
                System.out.println(Ansi.YELLOW + "Available: <none>" + Ansi.RESET);
            } else {
                System.out.println(Ansi.CYAN + "Available: " + Ansi.RESET + String.join(", ", strategies));
            }
            return;
        }
        EditResult result = facade.setHeroStrategy(strategyName);
        String color = result.success ? Ansi.GREEN : Ansi.RED;
        System.out.println(color + result.message + Ansi.RESET);
    }
}
