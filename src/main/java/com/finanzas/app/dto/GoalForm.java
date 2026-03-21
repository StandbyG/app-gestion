package com.finanzas.app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class GoalForm {
    private Long id;

    @NotBlank(message = "Ingresa el nombre de la meta.")
    private String name;

    @NotNull(message = "Ingresa el monto objetivo.")
    @DecimalMin(value = "0.01", message = "El objetivo debe ser mayor a 0.")
    private BigDecimal targetAmount;

    @NotNull(message = "Ingresa el ahorro actual.")
    @DecimalMin(value = "0.00", message = "El ahorro actual no puede ser negativo.")
    private BigDecimal currentAmount;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate targetDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getTargetAmount() { return targetAmount; }
    public void setTargetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; }
    public BigDecimal getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(BigDecimal currentAmount) { this.currentAmount = currentAmount; }
    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
}