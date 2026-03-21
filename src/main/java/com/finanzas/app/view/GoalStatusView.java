package com.finanzas.app.view;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GoalStatusView(Long id, String name, BigDecimal targetAmount, BigDecimal currentAmount, LocalDate targetDate, int progressPercent) {
}