package com.finanzas.app.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;

@Service
public class PasswordService {
    private static final Pattern LEGACY_SHA256 = Pattern.compile("^[0-9a-f]{64}$");

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String hashedPassword) {
        if (hashedPassword == null || hashedPassword.isBlank()) {
            return false;
        }
        if (isLegacySha256Hash(hashedPassword)) {
            return legacyHash(rawPassword).equals(hashedPassword);
        }
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }

    public boolean needsRehash(String hashedPassword) {
        return hashedPassword == null || hashedPassword.isBlank() || isLegacySha256Hash(hashedPassword);
    }

    String legacyHash(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No se pudo cifrar la contrasena.", e);
        }
    }

    private boolean isLegacySha256Hash(String hashedPassword) {
        return LEGACY_SHA256.matcher(hashedPassword).matches();
    }
}
