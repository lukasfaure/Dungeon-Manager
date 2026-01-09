package fr.communautedelanneau.dungeon.core.app;

import fr.communautedelanneau.dungeon.core.score.WaveSummary;

/**
 * Calcule les bonus de budget basés sur le score.
 * Respecte SRP : une seule responsabilité.
 */
public final class BudgetBonusCalculator {
    /**
     * Calcule le bonus de budget à partir du score d'une vague.
     * @param summary Résumé de la vague
     * @return Bonus de budget (0 si score négatif)
     */
    public int calculateBonus(WaveSummary summary) {
        if (summary == null) {
            return 0;
        }
        return Math.max(0, (int) (summary.score()*0.7));
    }
}
