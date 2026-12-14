package com.apotek.management;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ApotekManagementApplication {
    private static final String URL = "jdbc:mysql://localhost:3306/apotek_db?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static void main(String[] args) {
        System.out.println("================================");
        System.out.println("   APOTEK MANAGEMENT SYSTEM");
        System.out.println("================================");

        try (Connection connection = getConnection()) {
            System.out.println("Koneksi database berhasil!");
            System.out.println("Database: apotek_db");
        } catch (SQLException e) {
            System.out.println("Koneksi database gagal!");
            System.out.println(e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}