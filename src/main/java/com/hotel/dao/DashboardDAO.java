package com.hotel.dao;

import com.hotel.util.DatabaseConnection;
import java.sql.*;

public class DashboardDAO {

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