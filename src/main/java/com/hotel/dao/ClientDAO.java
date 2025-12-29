package com.hotel.dao;

import com.hotel.model.Client;
import com.hotel.util.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class ClientDAO {

    // Récupérer tous les clients
    public ObservableList<Client> getAllClients() {
        ObservableList<Client> clients = FXCollections.observableArrayList();
        String query = "SELECT * FROM clients ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                clients.add(new Client(
                        rs.getInt("id"),
                        rs.getString("nom_complet"),
                        rs.getString("email"),
                        rs.getString("telephone"),
                        rs.getString("historique")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clients;
    }

    // Ajouter un client (Prend un objet Client)
    public void addClient(Client client) {
        String query = "INSERT INTO clients (nom_complet, email, telephone, historique) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, client.getNomComplet());
            pstmt.setString(2, client.getEmail());
            pstmt.setString(3, client.getTelephone());
            pstmt.setString(4, client.getHistorique());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Modifier un client existant
    public void updateClient(Client client) {
        String query = "UPDATE clients SET nom_complet = ?, email = ?, telephone = ?, historique = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, client.getNomComplet());
            pstmt.setString(2, client.getEmail());
            pstmt.setString(3, client.getTelephone());
            pstmt.setString(4, client.getHistorique());
            pstmt.setInt(5, client.getId());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Supprimer un client
    public void deleteClient(int id) {
        String query = "DELETE FROM clients WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}