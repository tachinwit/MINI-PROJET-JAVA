package com.hotel.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSeeder {

    public static void seed() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                System.out.println("⚠️ Pas de connexion, seed annulé.");
                return;
            }

            // 1. On s'assure que la table users existe
            createUsersTable(conn);

            // 2. On vérifie si l'admin existe déjà
            if (!userExists(conn, "admin@hotel.com")) {
                createAdmin(conn);
            } else {
                System.out.println("ℹ️ L'admin existe déjà.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createUsersTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                "id SERIAL PRIMARY KEY, " +
                "email VARCHAR(100) UNIQUE NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'EMPLOYE'))" +
                ")";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    private static boolean userExists(Connection conn, String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private static void createAdmin(Connection conn) throws SQLException {
        // Attention: Dans un vrai projet, hachez le mot de passe (ex: BCrypt) !
        String sql = "INSERT INTO users (email, password, role) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "admin@hotel.com"); // Email
            pstmt.setString(2, "admin123");        // Mot de passe
            pstmt.setString(3, "ADMIN");           // Rôle

            pstmt.executeUpdate();
            System.out.println("✅ Admin créé avec succès (Email: admin@hotel.com / Pass: admin123)");
        }
    }
}