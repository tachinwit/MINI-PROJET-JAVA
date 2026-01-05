package com.hotel.dao;

import com.hotel.util.DatabaseConnection;
import java.sql.*;

public class ConfigDAO {

    public void updateConfig(String nomHotel, double taxe) {
        // On met à jour la ligne avec l'ID 1 (unique config)
        String sql = "UPDATE hotel_config SET nom_hotel = ?, taux_taxe = ? WHERE id = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomHotel);
            pstmt.setDouble(2, taxe);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public HotelConfig getConfig() {
        String sql = "SELECT nom_hotel, taux_taxe FROM hotel_config WHERE id = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return new HotelConfig(rs.getString("nom_hotel"), rs.getDouble("taux_taxe"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new HotelConfig("Hôtel Démo", 20.0); // Valeur par défaut
    }

    // Petite classe interne pour transporter les données
    public static class HotelConfig {
        public String nom;
        public double taxe;
        public HotelConfig(String nom, double taxe) { this.nom = nom; this.taxe = taxe; }
    }
}