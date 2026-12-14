package com.pos.repository;

import com.pos.entity.*;
import com.apotek.management.ApotekManagementApplication;
import com.pos.payment.Payment;
import com.pos.payment.CashPayment;
import com.pos.payment.NonCashPayment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;

//interface awal
public interface SaleRepository {
    Sale save(Sale sale);

    Sale findById(Long id);

    Sale findByTransactionNumber(String transactionNumber);

    List<Sale> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    class JdbcSaleRepository implements SaleRepository {
        @Override
        public Sale save(Sale sale) {
            String sql = "INSERT INTO sales " + "(transaction_number, cashier_id, sub_total, discount_total, "
                    + "total, completed, cancelled, created_at) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection connection = ApotekManagementApplication.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    PreparedStatement statement = connection.prepareStatement(
                            sql, Statement.RETURN_GENERATED_KEYS);

                    statement.setString(1, sale.getTransactionNumber());
                    statement.setLong(2, sale.getCashierId());
                    statement.setBigDecimal(3, sale.getSubTotal());
                    statement.setBigDecimal(4, sale.getDiscountTotal());
                    statement.setBigDecimal(5, sale.getTotal());
                    statement.setBoolean(6, sale.isCompleted());
                    statement.setBoolean(7, sale.isCancelled());
                    statement.setTimestamp(8, Timestamp.valueOf(sale.getCreatedAt()));
                    statement.executeUpdate();

                    ResultSet keys = statement.getGeneratedKeys();

                    if (keys.next()) {
                        sale.setId(keys.getLong(1));
                    } else {
                        throw new SQLException("ID transaksi gagal dibuat");
                    }

                    saveSaleItems(connection, sale);
                    savePayment(connection, sale);
                    connection.commit();

                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal menyimpan transaksi", e);
            }
            return sale;
        }

        private void saveSaleItems(Connection connection, Sale sale) throws SQLException {
            String sql = "INSERT INTO sale_items " + "(sale_id, medicine_id, medicine_name_snapshot, quantity, "
                    + "unit_price, discount_amount, line_total) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (SaleItem item : sale.getItems()) {
                    statement.setLong(1, sale.getId());
                    statement.setLong(2, item.getMedicineId());
                    statement.setString(3, item.getMedicineNameSnapshot());
                    statement.setInt(4, item.getQuantity());
                    statement.setBigDecimal(5, item.getUnitPrice());
                    statement.setBigDecimal(6, item.getDiscountAmount());
                    statement.setBigDecimal(7, item.getLineTotal());
                    statement.executeUpdate();
                }
            }
        }

        private void savePayment(Connection connection, Sale sale) throws SQLException {
            Payment payment = sale.getPayment();
            if (payment == null) {
                throw new IllegalArgumentException("Pembayaran belum tersedia");
            }

            String method;
            String reference = null;

            if (payment instanceof CashPayment) {
                method = "CASH";
            } else if (payment instanceof NonCashPayment) {
                method = "NON_CASH";
                reference = ((NonCashPayment) payment).getPaymentReference();
            } else {
                throw new IllegalArgumentException("Jenis pembayaran tidak dikenali");
            }

            String sql = "INSERT INTO payments "
                    + "(sale_id, payment_method, amount_paid, payment_reference, confirmed) "
                    + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, sale.getId());
                statement.setString(2, method);
                statement.setBigDecimal(3, payment.getAmountPaid());
                statement.setString(4, reference);
                statement.setBoolean(5, payment.isConfirmed());
                statement.executeUpdate();
            }
        }

        @Override
        public Sale findById(Long id) {
            String sql = "SELECT * FROM sales WHERE id = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, id);
                ResultSet result = statement.executeQuery();

                if (result.next()) {
                    return mapSale(result, connection);
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari transaksi", e);
            }
            return null;
        }

        @Override
        public Sale findByTransactionNumber(String transactionNumber) {
            String sql = "SELECT * FROM sales WHERE transaction_number = ?";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, transactionNumber);
                ResultSet result = statement.executeQuery();

                if (result.next()) {
                    return mapSale(result, connection);
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mencari nomor transaksi", e);
            }
            return null;
        }

        @Override
        public List<Sale> findByDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) {
            List<Sale> sales = new ArrayList<>();
            String sql = "SELECT * FROM sales " + "WHERE created_at BETWEEN ? AND ? " + "ORDER BY created_at DESC";
            try (Connection connection = ApotekManagementApplication.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setTimestamp(1, Timestamp.valueOf(startDate));
                statement.setTimestamp(2, Timestamp.valueOf(endDate));

                ResultSet result = statement.executeQuery();

                while (result.next()) {
                    sales.add(mapSale(result, connection));
                }

            } catch (SQLException e) {
                throw new RuntimeException("Gagal mengambil riwayat transaksi", e);
            }
            return sales;
        }

        private Sale mapSale(ResultSet result, Connection connection) throws SQLException {
            Sale sale = new Sale(result.getString("transaction_number"), result.getLong("cashier_id"),
                    result.getTimestamp("created_at").toLocalDateTime());
            sale.setId(result.getLong("id"));
            loadSaleItems(connection, sale);
            Payment payment = loadPayment(connection, sale.getId());
            if (payment != null) {
                sale.applyPayment(payment);
            }

            if (result.getBoolean("completed")) {
                sale.markCompleted();
            } else if (result.getBoolean("cancelled")) {
                sale.cancelPendingSale("Transaksi dibatalkan");
            }
            return sale;
        }

        private void loadSaleItems(Connection connection, Sale sale) throws SQLException {
            String sql = "SELECT * FROM sale_items WHERE sale_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, sale.getId());
                ResultSet result = statement.executeQuery();

                while (result.next()) {
                    SaleItem item = new SaleItem(
                            result.getLong("medicine_id"),
                            result.getString("medicine_name_snapshot"),
                            result.getInt("quantity"),
                            result.getBigDecimal("unit_price"),
                            result.getBigDecimal("discount_amount"));

                    item.setId(result.getLong("id"));
                    sale.addItem(item);
                }
            }
        }

        private Payment loadPayment(Connection connection, Long saleId) throws SQLException {
            String sql = "SELECT * FROM payments WHERE sale_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, saleId);
                ResultSet result = statement.executeQuery();
                if (result.next()) {
                    if (!result.getBoolean("confirmed")) {
                        return null;
                    }
                    String method = result.getString("payment_method");
                    java.math.BigDecimal amount = result.getBigDecimal("amount_paid");
                    if ("CASH".equals(method)) {
                        return new CashPayment(amount);
                    }

                    if ("NON_CASH".equals(method)) {
                        return new NonCashPayment(
                                amount,
                                result.getString("payment_reference"));
                    }
                }
            }
            return null;
        }
    }
}