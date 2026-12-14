package com.inventory.repository;

import com.inventory.entity.StockMovement;
import com.apotek.management.ApotekManagementApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public interface StockMovementRepository {
    void simpan(StockMovement movement);

    StockMovement cariByIdMovement(String idMovement);

    List<StockMovement> cariByIdBatch(String idBatch);

    List<StockMovement> findAll();

    class JdbcStockMovementRepository implements StockMovementRepository {

        @Override
        public void simpan(StockMovement movement) {
            String sql = "INSERT INTO stock_movements "
                    + "(id_movement, id_batch, perubahan_jumlah, jenis_pergerakan, alasan, dibuat_pada) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, movement.getIdMovement());
                statement.setString(2, movement.getIdBatch());
                statement.setInt(3, movement.getPerubahanJumlah());
                statement.setString(4, movement.getJenisPergerakan());
                statement.setString(5, movement.getAlasan());
                statement.setTimestamp(6, Timestamp.valueOf(movement.getDibuatPada()));
                statement.executeUpdate();

            } catch (SQLException e) {
                throw new RuntimeException("Gagal menyimpan histori pergerakan stok", e);
            }
        }

        @Override
        public StockMovement cariByIdMovement(String idMovement) {
            String sql = "SELECT * FROM stock_movements WHERE id_movement = ?";

            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, idMovement);
                ResultSet result = statement.executeQuery();
                if (result.next()) {
                    return mapStockMovement(result);
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari pergerakan stok", e);
            }
            return null;
        }

        @Override
        public List<StockMovement> cariByIdBatch(String idBatch) {
            List<StockMovement> movements = new ArrayList<>();
            String sql = "SELECT * FROM stock_movements " + "WHERE id_batch = ? " + "ORDER BY dibuat_pada DESC";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, idBatch);
                ResultSet result = statement.executeQuery();

                while (result.next()) {
                    movements.add(mapStockMovement(result));
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil histori batch", e);
            }
            return movements;
        }

        @Override
        public List<StockMovement> findAll() {
            List<StockMovement> movements = new ArrayList<>();
            String sql = "SELECT * FROM stock_movements ORDER BY dibuat_pada DESC";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    movements.add(mapStockMovement(result));
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil semua histori stok", e);
            }
            return movements;
        }

        private StockMovement mapStockMovement(ResultSet result) throws SQLException {
            Timestamp dibuatPada = result.getTimestamp("dibuat_pada");
            return new StockMovement(
                    result.getString("id_movement"),
                    result.getString("id_batch"),
                    result.getInt("perubahan_jumlah"),
                    result.getString("jenis_pergerakan"),
                    result.getString("alasan"),
                    dibuatPada.toLocalDateTime());
        }
    }
}