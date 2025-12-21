package com.hotel.dao;

import com.hotel.model.Room;
import com.hotel.util.DatabaseConnection; // Assurez-vous d'avoir créé cette classe dans com.hotel.util
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RoomDAO {

    // Récupérer toutes les chambres
    public ObservableList<Room> getAllRooms() {
        ObservableList<Room> rooms = FXCollections.observableArrayList();
        String query = "SELECT * FROM rooms ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Room room = new Room(
                        rs.getInt("id"),
                        rs.getString("numero"),
                        rs.getString("type"),
                        rs.getDouble("prix"),
                        rs.getString("etat")
                );
                rooms.add(room);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des chambres : " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }

    // Ajouter une nouvelle chambre
    public void addRoom(String numero, String type, double prix, String etat) {
        String query = "INSERT INTO rooms (numero, type, prix, etat) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, numero);
            pstmt.setString(2, type);
            pstmt.setDouble(3, prix);
            pstmt.setString(4, etat);

            pstmt.executeUpdate();
            System.out.println("Chambre " + numero + " ajoutée avec succès !");

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de la chambre : " + e.getMessage());
        }
    }

    // Supprimer une chambre
    public void deleteRoom(int id) {
        String query = "DELETE FROM rooms WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Chambre ID " + id + " supprimée.");

        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression : " + e.getMessage());
        }
    }

    // Mettre à jour le statut d'une chambre
    public void updateRoomStatus(int id, String newStatus) {
        String query = "UPDATE rooms SET etat = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}