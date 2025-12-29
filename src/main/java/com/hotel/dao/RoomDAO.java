package com.hotel.dao;

import com.hotel.model.Room;
import com.hotel.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class RoomDAO {

    // Récupérer toutes les chambres
    public ObservableList<Room> getAllRooms() {
        ObservableList<Room> rooms = FXCollections.observableArrayList();
        String query = "SELECT * FROM rooms ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement(); // Utilisation de Statement simple ici c'est suffisant
             ResultSet rs = stmt.executeQuery(query)) {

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

    // --- MISE À JOUR IMPORTANTE ICI ---
    // Ajouter une nouvelle chambre (Prend un objet Room en paramètre)
    public void addRoom(Room room) {
        String query = "INSERT INTO rooms (numero, type, prix, etat) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, room.getNumero());
            pstmt.setString(2, room.getType());
            pstmt.setDouble(3, room.getPrix());
            pstmt.setString(4, room.getEtat());

            pstmt.executeUpdate();
            System.out.println("Chambre " + room.getNumero() + " ajoutée avec succès !");

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de la chambre : " + e.getMessage());
            e.printStackTrace();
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
    // Mettre à jour les infos d'une chambre
    public void updateRoom(Room room) {
        String query = "UPDATE rooms SET numero = ?, type = ?, prix = ?, etat = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, room.getNumero());
            pstmt.setString(2, room.getType());
            pstmt.setDouble(3, room.getPrix());
            pstmt.setString(4, room.getEtat());
            pstmt.setInt(5, room.getId());

            pstmt.executeUpdate();
            System.out.println("Chambre ID " + room.getId() + " mise à jour.");

        } catch (SQLException e) {
            System.err.println("Erreur mise à jour chambre : " + e.getMessage());
            e.printStackTrace();
        }
    }
}