package com.hotel.dao;

import com.hotel.util.DatabaseConnection;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDAO {

    // --- MODIFICATION : Récupère les revenus mois par mois sur les 12 derniers mois ---
    public Map<String, Double> getLast12MonthsRevenue() {
        Map<String, Double> data = new LinkedHashMap<>(); // LinkedHashMap garde l'ordre d'insertion

        // Cette requête formate la date en "MM/YY" (ex: 01/25) pour l'affichage
        // et trie par année-mois pour que l'ordre chronologique soit respecté.
        String sql = "SELECT TO_CHAR(date_paiement, 'MM/YY') as etiquette, " +
                "       TO_CHAR(date_paiement, 'YYYY-MM') as tri, " +
                "       SUM(montant) as total " +
                "FROM payments " +
                "WHERE date_paiement > (CURRENT_DATE - INTERVAL '12 months') " +
                "GROUP BY etiquette, tri " +
                "ORDER BY tri ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String mois = rs.getString("etiquette"); // Ex: "12/25"
                double total = rs.getDouble("total");
                data.put(mois, total);
            }
            System.out.println("✅ Données Graphe (12 mois) : " + data);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    // --- Statistiques Globales ---
    public int getTotalRooms() {
        return getCount("SELECT COUNT(*) FROM rooms");
    }

    public int getOccupiedRooms() {
        return getCount("SELECT COUNT(*) FROM rooms WHERE etat = 'Occupée'");
    }

    public double getTotalRevenue() {
        String sql = "SELECT SUM(montant) FROM payments";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private int getCount(String sql) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}