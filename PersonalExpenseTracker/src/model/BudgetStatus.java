package model;

/**
 * Enum representing monthly budget utilization status.
 * NEAR threshold is defined as >= 80.0% and <= 100.0% of the monthly budget.
 */
public enum BudgetStatus {
    WITHIN("WITHIN BUDGET", "Spending is safely within budget (< 80%)."),
    NEAR("NEAR LIMIT", "Spending is approaching the budget limit (80% - 100%)."),
    EXCEEDED("EXCEEDED", "Spending has crossed the monthly budget (> 100%)!");

    private final String label;
    private final String alertMessage;

    BudgetStatus(String label, String alertMessage) {
        this.label = label;
        this.alertMessage = alertMessage;
    }

    public String getLabel() {
        return label;
    }

    public String getAlertMessage() {
        return alertMessage;
    }

    /**
     * Evaluates the BudgetStatus based on spent amount, budget limit, and near threshold.
     */
    public static BudgetStatus evaluate(double spent, double budget, double nearThresholdRatio) {
        if (budget <= 0) {
            return spent > 0 ? EXCEEDED : WITHIN;
        }
        double ratio = spent / budget;
        if (ratio > 1.0) {
            return EXCEEDED;
        } else if (ratio >= nearThresholdRatio) {
            return NEAR;
        } else {
            return WITHIN;
        }
    }
}
