package main.java.com.account.service;

import main.java.com.config.PasswordEncoder;
import main.java.com.account.entity.User;
import main.java.com.account.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = Objects.requireNonNull(userRepository, "UserRepository tidak boleh null");
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "PasswordEncoder tidak boleh null");
    }

    @Override
    public User loadUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Akun tidak ditemukan: " + username));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Akun dengan id " + id + " tidak ditemukan"));
    }

    public User registerMember(User user) {
        validateRegistration(user);
        user.setRole("MEMBER");
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    // Dibuat oleh admin: role hanya boleh ADMIN atau KASIR
    public User createStaff(User user) {
        validateRegistration(user);
        if (!user.hasRole("ADMIN") && !user.hasRole("KASIR")) {
            throw new IllegalArgumentException("Role staf harus ADMIN atau KASIR");
        }
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User updateStaff(Long id, User data) {
        if (!data.hasRole("ADMIN") && !data.hasRole("KASIR")) {
            throw new IllegalArgumentException("Role staf harus ADMIN atau KASIR");
        }
        User user = findById(id);
        user.setName(data.getName());
        user.setPhone(data.getPhone());
        user.setRole(data.getRole());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public void activate(Long id) {
        User user = findById(id);
        user.activate();
        userRepository.save(user);
    }

    public void deactivate(Long id) {
        User user = findById(id);
        user.deactivate();
        userRepository.save(user);
    }

    public void changePassword(Long id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter");
        }
        User user = findById(id);
        user.changePassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private void validateRegistration(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi");
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter");
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama wajib diisi");
        }
        user.setUsername(user.getUsername().trim());
        ensureUniqueUsername(user.getUsername());
    }

    private void ensureUniqueUsername(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username sudah dipakai");
        }
    }
}
