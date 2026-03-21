package com.finanzas.app.view;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record MonthlySummaryView(
        YearMonth period,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance,
        List<CategoryTotalView> expensesByCategory,
        List<EntryListItemView> filteredEntries,
        List<TrendPointView> trend,
        List<BudgetStatusView> budgets,
        List<GoalStatusView> goals,
        List<LoanStatusView> loans,
        List<AccountBalanceView> accountBalances,
        boolean monthClosed,
        int currentPage,
        int totalPages,
        long totalFilteredEntries
) {
}
