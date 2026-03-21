package com.finanzas.app.service;

import com.finanzas.app.dto.LoginForm;
import com.finanzas.app.dto.RegisterForm;
import com.finanzas.app.model.User;
import com.finanzas.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private FinanceService financeService;

    private final PasswordService passwordService = new PasswordService();

    @Test
    void registerStoresBcryptHash() {
        UserService userService = new UserService(userRepository, passwordService, financeService);
        RegisterForm form = new RegisterForm();
        form.setName("Ana");
        form.setEmail("ana@mail.com");
        form.setPassword("clave123");

        when(userRepository.existsByEmailIgnoreCase("ana@mail.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 7L);
            return saved;
        });

        User user = userService.register(form);

        assertNotNull(user.getId());
        assertTrue(user.getPasswordHash().startsWith("$2"));
        assertTrue(passwordService.matches("clave123", user.getPasswordHash()));
        verify(financeService).ensureDefaultAccount(user);
    }

    @Test
    void authenticateUpgradesLegacySha256Password() {
        UserService userService = new UserService(userRepository, passwordService, financeService);
        LoginForm form = new LoginForm();
        form.setEmail("ana@mail.com");
        form.setPassword("clave123");

        User legacyUser = new User("Ana", "ana@mail.com", passwordService.legacyHash("clave123"));
        ReflectionTestUtils.setField(legacyUser, "id", 9L);

        when(userRepository.findByEmailIgnoreCase("ana@mail.com")).thenReturn(Optional.of(legacyUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User authenticated = userService.authenticate(form);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertTrue(captor.getValue().getPasswordHash().startsWith("$2"));
        assertTrue(passwordService.matches("clave123", captor.getValue().getPasswordHash()));
        verify(financeService).ensureDefaultAccount(authenticated);
    }

    @Test
    void authenticateRejectsWrongPassword() {
        UserService userService = new UserService(userRepository, passwordService, financeService);
        LoginForm form = new LoginForm();
        form.setEmail("ana@mail.com");
        form.setPassword("mala");

        User user = new User("Ana", "ana@mail.com", passwordService.hash("correcta"));
        when(userRepository.findByEmailIgnoreCase("ana@mail.com")).thenReturn(Optional.of(user));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> userService.authenticate(form));

        assertEquals("Correo o contrasena incorrectos.", error.getMessage());
        verify(userRepository, never()).save(any(User.class));
        verify(financeService, never()).ensureDefaultAccount(any());
    }
}
