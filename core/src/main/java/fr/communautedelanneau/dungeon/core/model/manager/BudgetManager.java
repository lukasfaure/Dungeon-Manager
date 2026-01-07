package fr.communautedelanneau.dungeon.core.model.manager;

public class BudgetManager {
    private int remaining;

    public BudgetManager(int initialBudget) {
        this.remaining = initialBudget;
    }

    public int remaining() { 
        return remaining; 
    }

    public boolean canSpend(int cost) {
        return remaining >= cost;
    }

    public void spend(int cost) {
        if (canSpend(cost)) {
            remaining -= cost;
        }
    }

    public void refund(int amount) {
        remaining += amount;
    }
}