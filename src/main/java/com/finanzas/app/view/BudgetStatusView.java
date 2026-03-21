package com.finanzas.app.view;

import java.math.BigDecimal;

public record BudgetStatusView(String category, BigDecimal limitAmount, BigDecimal spent, BigDecimal remaining, boolean exceeded) {
}