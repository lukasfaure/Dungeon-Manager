package fr.communautedelanneau.dungeon.core.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.communautedelanneau.dungeon.core.model.manager.BudgetManager;

import static org.junit.jupiter.api.Assertions.*;

class BudgetManagerTest {
    private BudgetManager budget;

    @BeforeEach
    void setUp() {
        // On commence chaque test avec un budget de 100
        budget = new BudgetManager(100);
    }

    @Test
    void testRemainingInitial() {
        assertEquals(100, budget.remaining(), "Le budget initial devrait être de 100");
    }

    @Test
    void testCanSpend() {
        // Cas : on a assez
        assertTrue(budget.canSpend(50), "On devrait pouvoir dépenser 50/100");
        assertTrue(budget.canSpend(100), "On devrait pouvoir dépenser exactement 100/100");
        
        // Cas : on n'a plus assez
        assertFalse(budget.canSpend(101), "On ne peut pas dépenser 101 si on n'a que 100");
    }

    @Test
    void testSpendSuccess() {
        budget.spend(40);
        assertEquals(60, budget.remaining(), "Le budget devrait être de 60 après une dépense de 40");
        
        budget.spend(60);
        assertEquals(0, budget.remaining(), "Le budget devrait être à 0 après avoir tout dépensé");
    }

    @Test
    void testRefund() {
        budget.spend(30); // Reste 70
        budget.refund(10);
        assertEquals(80, budget.remaining(), "Le budget devrait remonter à 80 après un remboursement de 10");
    }

    @Test
    void testCombinaison() {
        // On simule l'achat de 3 monstres à 30 pièces
        int coutMonstre = 30;
        
        for(int i = 0; i < 3; i++) {
            if(budget.canSpend(coutMonstre)) {
                budget.spend(coutMonstre);
            }
        }
        
        assertEquals(10, budget.remaining(), "Après 3 achats à 30, il doit rester 10");
        assertFalse(budget.canSpend(coutMonstre), "On ne devrait plus pouvoir acheter un 4ème monstre");
    }
}