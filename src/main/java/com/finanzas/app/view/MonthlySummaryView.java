package com.finanzas.app.view;

import com.finanzas.app.model.FinanceEntry;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record MonthlySummaryView(
        YearMonth period,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance,
        List<CategoryTotalView> expensesByCategory,
        List<FinanceEntry> recentEntries
) {
}