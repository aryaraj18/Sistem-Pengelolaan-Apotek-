package com.inventory.repository;

import com.inventory.entity.StockBatch;
import com.apotek.management.ApotekManagementApplication;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public interface StockBatchRepository {
    void simpan(StockBatch batch);

    StockBatch cariByIdBatch(String idBatch);

    StockBatch cariBatchTersediaFEFO(Long idObat);

    void perbarui(StockBatch batch);

    List<StockBatch> findAll();

    class JdbcStockBatchRepository implements StockBatchRepository {
        @Override
        public void simpan(StockBatch batch) {
            String sql = "INSERT INTO stock_batches "
                    + "(id_batch, id_obat, jumlah_stok, tanggal_masuk, tanggal_kedaluwarsa) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, batch.getIdBatch());
                statement.setLong(2, batch.getIdObat());
                statement.setInt(3, batch.getJumlahStok());
                statement.setDate(4, Date.valueOf(batch.getTanggalMasuk()));

                if (batch.getTanggalKedaluwarsa() != null) {
                    statement.setDate(5, Date.valueOf(batch.getTanggalKedaluwarsa()));
                } else {
                    statement.setDate(5, null);
                }

                statement.executeUpdate();

            } catch (SQLException e) {
                throw new RuntimeException("Gagal menyimpan batch stok", e);
            }
        }

        @Override
        public StockBatch cariByIdBatch(String idBatch) {
            String sql = "SELECT * FROM stock_batches WHERE id_batch = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, idBatch);
                ResultSet result = statement.executeQuery();

                if (result.next()) {
                    return mapStockBatch(result);
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari batch stok", e);
            }
            return null;
        }

        @Override
        public StockBatch cariBatchTersediaFEFO(Long idObat) {
            String sql = "SELECT * FROM stock_batches "
                    + "WHERE id_obat = ? "
                    + "AND jumlah_stok > 0 "
                    + "AND (tanggal_kedaluwarsa IS NULL "
                    + "OR tanggal_kedaluwarsa >= CURDATE()) "
                    + "ORDER BY tanggal_kedaluwarsa IS NULL ASC, "
                    + "tanggal_kedaluwarsa ASC, tanggal_masuk ASC "
                    + "LIMIT 1";

            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, idObat);
                ResultSet result = statement.executeQuery();
                if (result.next()) {
                    return mapStockBatch(result);
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari batch FEFO", e);
            }
            return null;
        }

        @Override
        public void perbarui(StockBatch batch) {
            String sql = "UPDATE stock_batches SET " + "jumlah_stok = ?, " + "tanggal_kedaluwarsa = ? "
                    + "WHERE id_batch = ?";

            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, batch.getJumlahStok());

                if (batch.getTanggalKedaluwarsa() != null) {
                    statement.setDate(2, Date.valueOf(batch.getTanggalKedaluwarsa()));
                } else {
                    statement.setDate(2, null);
                }

                statement.setString(3, batch.getIdBatch());
                int affectedRows = statement.executeUpdate();

                if (affectedRows == 0) {
                    throw new IllegalArgumentException("Batch stok tidak ditemukan");
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal memperbarui batch stok", e);
            }
        }

        @Override
        public List<StockBatch> findAll() {
            List<StockBatch> batches = new ArrayList<>();
            String sql = "SELECT * FROM stock_batches ORDER BY tanggal_masuk ASC";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    batches.add(mapStockBatch(result));
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil semua batch stok", e);
            }
            return batches;
        }

        private StockBatch mapStockBatch(ResultSet result) throws SQLException {
            Date tanggalKedaluwarsa = result.getDate("tanggal_kedaluwarsa");
            return new StockBatch(
                    result.getString("id_batch"),
                    result.getLong("id_obat"),
                    result.getInt("jumlah_stok"),
                    result.getDate("tanggal_masuk").toLocalDate(),
                    tanggalKedaluwarsa == null
                            ? null
                            : tanggalKedaluwarsa.toLocalDate());
        }
    }
}