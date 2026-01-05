package com.hotel.dao;

import java.time.LocalDate;
import com.hotel.model.Reservation;
import com.hotel.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class ReservationDAO {

    public ObservableList<Reservation> getAllReservations() {
        ObservableList<Reservation> list = FXCollections.observableArrayList();
        String sql = "SELECT r.id, r.client_id, r.room_id, r.date_arrivee, r.date_depart, r.statut, " +
                "c.nom_complet, rm.numero " +
                "FROM reservations r " +
                "JOIN clients c ON r.client_id = c.id " +
                "JOIN rooms rm ON r.room_id = rm.id " +
                "ORDER BY r.date_arrivee DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Reservation(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("room_id"),
                        rs.getDate("date_arrivee").toLocalDate(),
                        rs.getDate("date_depart").toLocalDate(),
                        rs.getString("statut"),
                        rs.getString("nom_complet"),
                        rs.getString("numero")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Pour le Dashboard
    public ObservableList<Reservation> getRecentReservations() {
        ObservableList<Reservation> list = FXCollections.observableArrayList();
        String sql = "SELECT r.id, r.client_id, r.room_id, r.date_arrivee, r.date_depart, r.statut, " +
                "c.nom_complet, rm.numero " +
                "FROM reservations r " +
                "JOIN clients c ON r.client_id = c.id " +
                "JOIN rooms rm ON r.room_id = rm.id " +
                "ORDER BY r.id DESC LIMIT 5";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Reservation(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getInt("room_id"),
                        rs.getDate("date_arrivee").toLocalDate(),
                        rs.getDate("date_depart").toLocalDate(),
                        rs.getString("statut"),
                        rs.getString("nom_complet"),
                        rs.getString("numero")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // AJOUTER UNE RÉSERVATION
    public void addReservation(Reservation reservation) {
        String sql = "INSERT INTO reservations (client_id, room_id, date_arrivee, date_depart, statut) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservation.getClientId());
            pstmt.setInt(2, reservation.getRoomId());
            pstmt.setDate(3, java.sql.Date.valueOf(reservation.getDateArrivee()));
            pstmt.setDate(4, java.sql.Date.valueOf(reservation.getDateDepart()));
            pstmt.setString(5, reservation.getStatut()); // Utilise le statut choisi (plus forcé à Confirmée)

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- NOUVEAU : METTRE À JOUR UNE RÉSERVATION ---
    public void updateReservation(Reservation reservation) {
        String sql = "UPDATE reservations SET client_id=?, room_id=?, date_arrivee=?, date_depart=?, statut=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, reservation.getClientId());
            pstmt.setInt(2, reservation.getRoomId());
            pstmt.setDate(3, java.sql.Date.valueOf(reservation.getDateArrivee()));
            pstmt.setDate(4, java.sql.Date.valueOf(reservation.getDateDepart()));
            pstmt.setString(5, reservation.getStatut());
            pstmt.setInt(6, reservation.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteReservation(int id) {
        String sql = "DELETE FROM reservations WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // --- CORRECTION : isRoomAvailable avec exclusion d'ID ---
    // excludeResId : ID de la réservation à ignorer (utile pour la modification)
    // Mettre 0 si c'est une nouvelle réservation.
    public boolean isRoomAvailable(int roomId, LocalDate start, LocalDate end, int excludeResId) {
        String sql = "SELECT COUNT(*) FROM reservations WHERE room_id = ? AND id != ? AND statut != 'Annulée' AND " +
                "((date_arrivee < ? AND date_depart > ?) OR " +  // Chevauchement
                "(date_arrivee >= ? AND date_arrivee < ?) OR " + // Début dedans
                "(date_depart > ? AND date_depart <= ?))";       // Fin dedans

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, roomId);
            pstmt.setInt(2, excludeResId); // On exclut l'ID actuel

            java.sql.Date sDate = java.sql.Date.valueOf(start);
            java.sql.Date eDate = java.sql.Date.valueOf(end);

            // Logique de chevauchement SQL simplifiée ici pour la lecture,
            // mais l'idée est de vérifier si les périodes se croisent.
            // Une logique robuste souvent utilisée : NOT (end1 <= start2 OR start1 >= end2)

            // On réutilise votre logique SQL paramétrée :
            pstmt.setDate(3, eDate);
            pstmt.setDate(4, sDate);
            pstmt.setDate(5, sDate);
            pstmt.setDate(6, eDate);
            pstmt.setDate(7, sDate);
            pstmt.setDate(8, eDate);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0; // 0 conflit = Disponible
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}