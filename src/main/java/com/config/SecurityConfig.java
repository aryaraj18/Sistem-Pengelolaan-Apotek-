package main.java.com.config;

import main.java.com.account.entity.User;
import main.java.com.account.service.UserService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = Objects.requireNonNull(userService, "UserService tidak boleh null");
    }

    public boolean canAccess(String path, User user) {
        if (path == null) {
            return false;
        }
        if (path.equals("/login") || path.equals("/register")
                || path.startsWith("/css/") || path.startsWith("/js/")) {
            return true;
        }
        if (user == null || !user.isActive()) {
            return false;
        }
        if (isUnder(path, "/admin")) {
            return user.hasRole("ADMIN");
        }
        if (isUnder(path, "/pos")) {
            return user.hasRole("KASIR") || user.hasRole("ADMIN");
        }
        return true;
    }

    public static PasswordEncoder passwordEncoder() {
        return new Sha256PasswordEncoder();
    }

    public User authenticate(String username, String rawPassword) {
        User user;
        try {
            user = userService.loadUserByUsername(username);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Username atau password salah");
        }
        if (!user.isActive()) {
            throw new IllegalStateException("Akun tidak aktif");
        }
        if (!passwordEncoder().matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Username atau password salah");
        }
        return user;
    }

    private boolean isUnder(String path, String base) {
        return path.equals(base) || path.startsWith(base + "/");
    }

    private static class Sha256PasswordEncoder implements PasswordEncoder {

        private static final SecureRandom RANDOM = new SecureRandom();

        @Override
        public String encode(String rawPassword) {
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            return Base64.getEncoder().encodeToString(salt) + ":" + hash(salt, rawPassword);
        }

        @Override
        public boolean matches(String rawPassword, String storedHash) {
            if (rawPassword == null || storedHash == null) {
                return false;
            }
            String[] parts = storedHash.split(":");
            if (parts.length != 2) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            String expected = hash(salt, rawPassword);
            return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    parts[1].getBytes(StandardCharsets.UTF_8));
        }

        private String hash(byte[] salt, String rawPassword) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update(salt);
                byte[] result = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
                return Base64.getEncoder().encodeToString(result);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 tidak tersedia", e);
            }
        }
    }
}
