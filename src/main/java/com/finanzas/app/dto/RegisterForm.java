package com.finanzas.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterForm {
    @NotBlank(message = "Ingresa tu nombre.")
    @Size(max = 80, message = "El nombre es demasiado largo.")
    private String name;

    @NotBlank(message = "Ingresa tu correo.")
    @Email(message = "Ingresa un correo valido.")
    private String email;

    @NotBlank(message = "Ingresa una contrasena.")
    @Size(min = 6, message = "La contrasena debe tener al menos 6 caracteres.")
    private String password;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}