package com.finanzas.app.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {
    private final PasswordService passwordService = new PasswordService();

    @Test
    void hashesNewPasswordsWithBcrypt() {
        String hash = passwordService.hash("secreto123");

        assertNotEquals("secreto123", hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(passwordService.matches("secreto123", hash));
        assertFalse(passwordService.needsRehash(hash));
    }

    @Test
    void stillMatchesLegacySha256Hashes() {
        String legacyHash = passwordService.legacyHash("secreto123");

        assertTrue(passwordService.matches("secreto123", legacyHash));
        assertTrue(passwordService.needsRehash(legacyHash));
        assertFalse(passwordService.matches("otro", legacyHash));
    }
}
