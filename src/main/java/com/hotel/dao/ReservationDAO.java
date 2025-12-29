package com.hotel.dao;

import com.hotel.model.Reservation;
import com.hotel.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class ReservationDAO {

    public ObservableList<Reservation> getRecentReservations() {
        ObservableList<Reservation> list = FXCollections.observableArrayList();

        // Requête SQL pour récupérer les 5 dernières réservations avec noms clients et numéros chambres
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
}