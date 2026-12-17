package com.catalog.repository;

import com.catalog.entity.Medicine;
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

public interface MedicineRepository {
    Optional<Medicine> findByCode(String code);

    boolean existsByCode(String code);

    List<Medicine> search(String keywords);

    List<Medicine> findByActiveTrue();

    List<Medicine> findAll();

    Optional<Medicine> findById(Long id);

    Medicine save(Medicine medicine);
    void delete(Long id);
    
    class JdbcMedicineRepository implements MedicineRepository {
        @Override
        public Optional<Medicine> findByCode(String code) {
            String sql = "SELECT * FROM medicines WHERE code = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, code);
                ResultSet result = statement.executeQuery();
                if (result.next()) {
                    return Optional.of(mapMedicine(result));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari obat berdasarkan kode", e);
            }
            return Optional.empty();
        }

        @Override
        public boolean existsByCode(String code) {
            String sql = "SELECT id FROM medicines WHERE code = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, code);
                ResultSet result = statement.executeQuery();
                return result.next();
            } catch (SQLException e) {
                throw new RuntimeException("Gagal memeriksa kode obat", e);
            }
        }

        @Override
        public List<Medicine> search(String keywords) {
            List<Medicine> medicines = new ArrayList<>();
            String sql = "SELECT * FROM medicines " + "WHERE code LIKE ? OR name LIKE ? OR category LIKE ? "
                    + "ORDER BY id ASC";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                String keyword = "%" + keywords + "%";

                statement.setString(1, keyword);
                statement.setString(2, keyword);
                statement.setString(3, keyword);

                ResultSet result = statement.executeQuery();

                while (result.next()) {
                    medicines.add(mapMedicine(result));
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari data obat", e);
            }
            return medicines;
        }

        @Override
        public List<Medicine> findByActiveTrue() {
            List<Medicine> medicines = new ArrayList<>();
            String sql = "SELECT * FROM medicines WHERE active = TRUE ORDER BY id ASC";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    medicines.add(mapMedicine(result));
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil obat aktif", e);
            }
            return medicines;
        }

        @Override
        public List<Medicine> findAll() {
            List<Medicine> medicines = new ArrayList<>();
            String sql = "SELECT * FROM medicines ORDER BY id ASC";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    medicines.add(mapMedicine(result));
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil semua data obat", e);
            }
            return medicines;
        }

        @Override
        public Optional<Medicine> findById(Long id) {
            String sql = "SELECT * FROM medicines WHERE id = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, id);

                ResultSet result = statement.executeQuery();

                if (result.next()) {
                    return Optional.of(mapMedicine(result));
                }
            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari obat berdasarkan ID", e);
            }
            return Optional.empty();
        }

        @Override
        public Medicine save(Medicine medicine) {
            if (medicine.getId() == null) {
                String sql = "INSERT INTO medicines " + "(code, name, category, unit, sell_price, minimum_stock, "
                        + "description, active, created_at, updated_at) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (Connection connection = ApotekManagementApplication.getConnection();
                        PreparedStatement statement = connection.prepareStatement(
                                sql, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, medicine.getCode());
                    statement.setString(2, medicine.getName());
                    statement.setString(3, medicine.getCategory());
                    statement.setString(4, medicine.getUnit());
                    statement.setBigDecimal(5, medicine.getSellPrice());
                    statement.setInt(6, medicine.getMinimumStock());
                    statement.setString(7, medicine.getDescription());
                    statement.setBoolean(8, medicine.isActive());
                    statement.setTimestamp(9, Timestamp.valueOf(medicine.getCreatedAt()));
                    statement.setTimestamp(10, Timestamp.valueOf(medicine.getUpdatedAt()));

                    statement.executeUpdate();

                    ResultSet keys = statement.getGeneratedKeys();

                    if (keys.next()) {
                        medicine.setId(keys.getLong(1));
                    }

                } catch (SQLException e) {
                    throw new RuntimeException("Gagal menyimpan data obat", e);
                }
            } else {
                String sql = "UPDATE medicines SET " + "code = ?, name = ?, category = ?, unit = ?, "
                        + "sell_price = ?, minimum_stock = ?, description = ?, " + "active = ?, updated_at = ? "
                        + "WHERE id = ?";

                try (Connection connection = ApotekManagementApplication.getConnection();
                        PreparedStatement statement = connection.prepareStatement(sql)) {

                    statement.setString(1, medicine.getCode());
                    statement.setString(2, medicine.getName());
                    statement.setString(3, medicine.getCategory());
                    statement.setString(4, medicine.getUnit());
                    statement.setBigDecimal(5, medicine.getSellPrice());
                    statement.setInt(6, medicine.getMinimumStock());
                    statement.setString(7, medicine.getDescription());
                    statement.setBoolean(8, medicine.isActive());
                    statement.setTimestamp(9, Timestamp.valueOf(medicine.getUpdatedAt()));
                    statement.setLong(10, medicine.getId());

                    int affectedRows = statement.executeUpdate();

                    if (affectedRows == 0) {
                        throw new IllegalArgumentException("Obat tidak ditemukan");
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("Gagal memperbarui data obat", e);
                }
            }
            return medicine;
        }
        
                @Override
        public void delete(Long id) {
            String[] queries = {
                    "DELETE FROM stock_movements WHERE id_batch IN "
                            + "(SELECT id_batch FROM stock_batches WHERE id_obat = ?)",
                    "DELETE FROM stock_batches WHERE id_obat = ?",
                    "DELETE FROM medicines WHERE id = ?" };
            try (Connection connection = ApotekManagementApplication.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    for (String sql : queries) {
                        try (PreparedStatement statement = connection.prepareStatement(sql)) {
                            statement.setLong(1, id);
                            statement.executeUpdate();
                        }
                    }
                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                }
            } catch (java.sql.SQLIntegrityConstraintViolationException e) {
                throw new IllegalStateException(
                        "Obat tidak bisa dihapus karena sudah pernah terjual. Gunakan Nonaktifkan.", e);
            } catch (SQLException e) {
                throw new RuntimeException("Gagal menghapus obat", e);
            }
        }
        
        private Medicine mapMedicine(ResultSet result) throws SQLException {
            Medicine medicine = new Medicine();

            medicine.setId(result.getLong("id"));
            medicine.setCode(result.getString("code"));
            medicine.setName(result.getString("name"));
            medicine.setCategory(result.getString("category"));
            medicine.setUnit(result.getString("unit"));
            medicine.setSellPrice(result.getBigDecimal("sell_price"));
            medicine.setMinimumStock(result.getInt("minimum_stock"));
            medicine.setDescription(result.getString("description"));
            medicine.setActive(result.getBoolean("active"));

            Timestamp createdAt = result.getTimestamp("created_at");
            Timestamp updatedAt = result.getTimestamp("updated_at");

            if (createdAt != null) {
                medicine.setCreatedAt(createdAt.toLocalDateTime());
            }

            if (updatedAt != null) {
                medicine.setUpdatedAt(updatedAt.toLocalDateTime());
            }
            return medicine;
        }
    }
}