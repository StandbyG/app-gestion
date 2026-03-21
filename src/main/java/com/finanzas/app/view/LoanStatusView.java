package com.finanzas.app.view;

import com.finanzas.app.model.LoanDirection;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanStatusView(Long id, String title, String counterparty, LoanDirection direction, BigDecimal principalAmount, BigDecimal paidAmount, BigDecimal outstandingAmount, LocalDate dueDate, String statusLabel) {
}