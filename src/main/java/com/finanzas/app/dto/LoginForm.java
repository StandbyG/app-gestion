package com.finanzas.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginForm {
    @NotBlank(message = "Ingresa tu correo.")
    @Email(message = "Ingresa un correo valido.")
    private String email;

    @NotBlank(message = "Ingresa tu contrasena.")
    private String password;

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