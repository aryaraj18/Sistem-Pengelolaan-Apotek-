package main.java.com.account.repository;

import main.java.com.account.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    List<User> findByRole(String role);

    List<User> findByActive(boolean active);

    User save(User user);

    Optional<User> findById(Long id);

    List<User> findAll();
}
