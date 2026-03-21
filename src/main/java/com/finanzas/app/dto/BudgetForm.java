package com.finanzas.app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.YearMonth;

public class BudgetForm {
    @NotBlank(message = "Ingresa la categoria a presupuestar.")
    private String category;

    @NotNull(message = "Ingresa un limite.")
    @DecimalMin(value = "0.01", message = "El limite debe ser mayor a 0.")
    private BigDecimal limitAmount;

    @NotNull(message = "Selecciona el mes.")
    @DateTimeFormat(pattern = "yyyy-MM")
    private YearMonth period = YearMonth.now();

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getLimitAmount() { return limitAmount; }
    public void setLimitAmount(BigDecimal limitAmount) { this.limitAmount = limitAmount; }
    public YearMonth getPeriod() { return period; }
    public void setPeriod(YearMonth period) { this.period = period; }
}