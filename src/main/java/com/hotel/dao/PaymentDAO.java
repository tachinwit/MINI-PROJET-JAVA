package com.hotel.dao;

import com.hotel.model.Payment;
import com.hotel.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class PaymentDAO {

    // Récupérer tous les paiements avec le nom du client associé
    public ObservableList<Payment> getAllPayments() {
        ObservableList<Payment> list = FXCollections.observableArrayList();
        String sql = "SELECT p.id, p.reservation_id, p.date_paiement, p.montant, p.methode, c.nom_complet " +
                "FROM payments p " +
                "JOIN reservations r ON p.reservation_id = r.id " +
                "JOIN clients c ON r.client_id = c.id " +
                "ORDER BY p.date_paiement DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Payment(
                        rs.getInt("id"),
                        rs.getInt("reservation_id"),
                        rs.getDate("date_paiement").toLocalDate(),
                        rs.getDouble("montant"),
                        rs.getString("methode"),
                        rs.getString("nom_complet")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Ajouter un nouveau paiement
    public boolean addPayment(int reservationId, double montant, String methode, Date date) {
        String sql = "INSERT INTO payments (reservation_id, montant, methode, date_paiement) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservationId);
            pstmt.setDouble(2, montant);
            pstmt.setString(3, methode);
            pstmt.setDate(4, date);

            int rows = pstmt.executeUpdate();
            return rows > 0; // Retourne true si l'insertion a réussi

        } catch (SQLException e) {
            System.err.println("Erreur SQL Paiement : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // --- C'EST CETTE MÉTHODE QUI MANQUAIT ---
    public void deletePayment(int id) {
        String sql = "DELETE FROM payments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Paiement ID " + id + " supprimé.");

        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression paiement : " + e.getMessage());
            e.printStackTrace();
        }
    }
}