package com.zorvyn.project.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal netBalance,
        Map<String, BigDecimal> categoryTotals,
        List<TransactionResponse> recentTransactions,
        List<MonthlyTrend> monthlyTrends
) {
    public record MonthlyTrend(
            String month,
            BigDecimal income,
            BigDecimal expenses
    ) {}
}
