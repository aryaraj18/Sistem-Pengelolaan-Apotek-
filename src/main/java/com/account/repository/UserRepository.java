package com.account.repository;

import com.account.entity.User;
import com.apotek.management.ApotekManagementApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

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

    class JdbcUserRepository implements UserRepository {
        @Override
        public Optional<User> findByUsername(String username) {
            String sql = "SELECT * FROM users WHERE username = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, username);
                ResultSet result = statement.executeQuery();
                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari username", e);
            }
            return Optional.empty();
        }

        @Override
        public boolean existsByUsername(String username) {
            String sql = "SELECT id FROM users WHERE username = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, username);
                ResultSet result = statement.executeQuery();
                return result.next();
            } catch (SQLException e) {
                throw new RuntimeException("Gagal memeriksa username", e);
            }
        }

        @Override
        public List<User> findByRole(String role) {
            List<User> users = new ArrayList<>();
            String sql = "SELECT * FROM users WHERE role = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, role);
                ResultSet result = statement.executeQuery();
                while (result.next()) {
                    users.add(mapUser(result));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil data pengguna", e);
            }
            return users;
        }

        @Override
        public List<User> findByActive(boolean active) {
            List<User> users = new ArrayList<>();
            String sql = "SELECT * FROM users WHERE active = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBoolean(1, active);
                ResultSet result = statement.executeQuery();
                while (result.next()) {
                    users.add(mapUser(result));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil data pengguna", e);
            }
            return users;
        }

        @Override
        public User save(User user) {
            if (user.getId() == null) {
                String sql = "INSERT INTO users "
                        + "(username, password_hash, name, phone, role, active, created_at, updated_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (Connection connection = ApotekManagementApplication.getConnection();
                        PreparedStatement statement = connection.prepareStatement(
                                sql, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, user.getUsername());
                    statement.setString(2, user.getPasswordHash());
                    statement.setString(3, user.getName());
                    statement.setString(4, user.getPhone());
                    statement.setString(5, user.getRole());
                    statement.setBoolean(6, user.isActive());
                    statement.setTimestamp(7, Timestamp.valueOf(user.getCreatedAt()));
                    statement.setTimestamp(8, Timestamp.valueOf(user.getUpdatedAt()));
                    statement.executeUpdate();

                    ResultSet keys = statement.getGeneratedKeys();
                    if (keys.next()) {
                        user.setId(keys.getLong(1));
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("Gagal menyimpan pengguna", e);
                }
            } else {
                String sql = "UPDATE users SET username = ?, password_hash = ?, "
                        + "name = ?, phone = ?, role = ?, active = ?, updated_at = ? " + "WHERE id = ?";
                try (Connection connection = ApotekManagementApplication.getConnection();
                        PreparedStatement statement = connection.prepareStatement(sql)) {

                    statement.setString(1, user.getUsername());
                    statement.setString(2, user.getPasswordHash());
                    statement.setString(3, user.getName());
                    statement.setString(4, user.getPhone());
                    statement.setString(5, user.getRole());
                    statement.setBoolean(6, user.isActive());
                    statement.setTimestamp(7, Timestamp.valueOf(user.getUpdatedAt()));
                    statement.setLong(8, user.getId());
                    int affectedRows = statement.executeUpdate();
                    if (affectedRows == 0) {
                        throw new IllegalArgumentException("Pengguna tidak ditemukan");
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("Gagal memperbarui pengguna", e);
                }
            }
            return user;
        }

        @Override
        public Optional<User> findById(Long id) {
            String sql = "SELECT * FROM users WHERE id = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                ResultSet result = statement.executeQuery();
                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari pengguna", e);
            }
            return Optional.empty();
        }

        @Override
        public List<User> findAll() {
            List<User> users = new ArrayList<>();
            String sql = "SELECT * FROM users ORDER BY id ASC";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    users.add(mapUser(result));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil semua pengguna", e);
            }
            return users;
        }

        private User mapUser(ResultSet result) throws SQLException {
            User user = new User();

            user.setId(result.getLong("id"));
            user.setUsername(result.getString("username"));
            user.setPasswordHash(result.getString("password_hash"));
            user.setName(result.getString("name"));
            user.setPhone(result.getString("phone"));
            user.setRole(result.getString("role"));
            user.setActive(result.getBoolean("active"));

            Timestamp createdAt = result.getTimestamp("created_at");
            Timestamp updatedAt = result.getTimestamp("updated_at");

            if (createdAt != null) {
                user.setCreatedAt(createdAt.toLocalDateTime());
            }

            if (updatedAt != null) {
                user.setUpdatedAt(updatedAt.toLocalDateTime());
            }
            return user;
        }
    }
}
