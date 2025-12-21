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

    // Ajouter un client
    public void addClient(String nom, String email, String tel, String historique) {
        String query = "INSERT INTO clients (nom_complet, email, telephone, historique) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, nom);
            pstmt.setString(2, email);
            pstmt.setString(3, tel);
            pstmt.setString(4, historique);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}