package com.smartfinance.calculators;

import com.smartfinance.models.Budget;
import com.smartfinance.models.Expense;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class BudgetCalculatorTest {

    @Test
    public void consumptionExpenses_excludesEmiCategoryByDefault() {
        Expense food = new Expense();
        food.setCategory("Food");
        food.setAmountPaise(300000L);

        Expense emi = new Expense();
        emi.setCategory("EMI");
        emi.setAmountPaise(1500000L);

        assertEquals(300000L, BudgetCalculator.sumConsumptionExpensesPaise(Arrays.asList(food, emi), "TOTAL"));
        assertEquals(1500000L, BudgetCalculator.sumDebtRepaymentExpensesPaise(Arrays.asList(food, emi)));
    }

    @Test
    public void budgetEvaluation_triggers50_75_90_100AlertsAccurately() {
        Budget b = new Budget();
        b.setLimitAmountPaise(1000000L); // ₹10,000

        assertEquals("ALERT_50", BudgetCalculator.evaluate(b, 500000L).alertLevel);
        assertEquals("ALERT_75", BudgetCalculator.evaluate(b, 750000L).alertLevel);
        assertEquals("ALERT_90", BudgetCalculator.evaluate(b, 920000L).alertLevel);
        assertEquals("EXCEEDED_100", BudgetCalculator.evaluate(b, 1050000L).alertLevel);
        assertEquals(-50000L, BudgetCalculator.evaluate(b, 1050000L).remainingPaise);
    }
}
