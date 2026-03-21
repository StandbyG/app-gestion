package com.finanzas.app.view;

import java.math.BigDecimal;

public record TrendPointView(String label, BigDecimal income, BigDecimal expense, BigDecimal balance, int incomeHeight, int expenseHeight) {
}