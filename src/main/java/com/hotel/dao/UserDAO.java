package com.hotel.dao;

import com.hotel.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean validateLogin(String email, String password) {
        String query = "SELECT * FROM users WHERE email = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, email);
            pstmt.setString(2, password); // Attention: en prod, utilisez le hachage (BCrypt)

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next(); // Renvoie true si un utilisateur est trouvé
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}