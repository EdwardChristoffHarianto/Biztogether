package com.example.biztogether;

public class FinancialSummary {
    public final double totalRevenue;
    public final double totalExpenses;
    public final double netProfit;

    public FinancialSummary(double totalRevenue, double totalExpenses) {
        this.totalRevenue = totalRevenue;
        this.totalExpenses = totalExpenses;
        this.netProfit = totalRevenue - totalExpenses;
    }
}
