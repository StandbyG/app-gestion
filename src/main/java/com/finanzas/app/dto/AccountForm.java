package com.finanzas.app.dto;

import com.finanzas.app.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AccountForm {
    @NotBlank(message = "Ingresa un nombre para la cuenta.")
    @Size(max = 70, message = "El nombre es demasiado largo.")
    private String name;

    @NotNull(message = "Selecciona un tipo de cuenta.")
    private AccountType type = AccountType.EFECTIVO;

    @NotBlank(message = "Selecciona un color.")
    private String color = "#c7663b";

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public AccountType getType() { return type; }
    public void setType(AccountType type) { this.type = type; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}