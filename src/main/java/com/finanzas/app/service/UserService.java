package com.finanzas.app.service;

import com.finanzas.app.dto.LoginForm;
import com.finanzas.app.dto.RegisterForm;
import com.finanzas.app.model.User;
import com.finanzas.app.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final FinanceService financeService;

    public UserService(UserRepository userRepository, PasswordService passwordService, FinanceService financeService) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.financeService = financeService;
    }

    public User register(RegisterForm form) {
        String normalizedEmail = normalizeEmail(form.getEmail());
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Ese correo ya esta registrado.");
        }

        User user = userRepository.save(new User(form.getName().trim(), normalizedEmail, passwordService.hash(form.getPassword())));
        financeService.ensureDefaultAccount(user);
        return user;
    }

    public User authenticate(LoginForm form) {
        String normalizedEmail = normalizeEmail(form.getEmail());
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("Correo o contrasena incorrectos."));

        if (!passwordService.matches(form.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Correo o contrasena incorrectos.");
        }

        if (passwordService.needsRehash(user.getPasswordHash())) {
            user.updatePasswordHash(passwordService.hash(form.getPassword()));
            user = userRepository.save(user);
        }

        financeService.ensureDefaultAccount(user);
        return user;
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
