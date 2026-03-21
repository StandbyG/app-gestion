package com.finanzas.app.dto;

import com.finanzas.app.model.EntryType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EntryForm {
    private Long id;

    @NotNull(message = "Selecciona si es ingreso o gasto.")
    private EntryType type = EntryType.GASTO;

    @NotNull(message = "Selecciona una cuenta.")
    private Long accountId;

    @NotBlank(message = "Ingresa una categoria.")
    @Size(max = 60, message = "La categoria es demasiado larga.")
    private String category;

    @NotBlank(message = "Ingresa una descripcion.")
    @Size(max = 160, message = "La descripcion es demasiado larga.")
    private String description;

    @NotNull(message = "Ingresa un monto.")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0.")
    private BigDecimal amount;

    @NotNull(message = "Selecciona una fecha.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate entryDate = LocalDate.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public EntryType getType() { return type; }
    public void setType(EntryType type) { this.type = type; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }
}