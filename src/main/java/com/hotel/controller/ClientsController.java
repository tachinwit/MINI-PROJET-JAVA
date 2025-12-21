package com.hotel.controller;

import com.hotel.dao.ClientDAO;
import com.hotel.model.Client;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ClientsController {

    @FXML private TextField rechercheField;
    @FXML private TableView<Client> clientsTable;

    @FXML private TableColumn<Client, Integer> idColumn;
    @FXML private TableColumn<Client, String> nomCompletColumn;
    @FXML private TableColumn<Client, String> emailColumn;
    @FXML private TableColumn<Client, String> telephoneColumn;
    @FXML private TableColumn<Client, String> historiqueColumn;
    @FXML private TableColumn<Client, String> actionsColumn; // Pour les boutons (à faire plus tard)

    @FXML
    public void initialize() {
        // 1. Lier les colonnes aux données
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        nomCompletColumn.setCellValueFactory(cellData -> cellData.getValue().nomCompletProperty());
        emailColumn.setCellValueFactory(cellData -> cellData.getValue().emailProperty());
        telephoneColumn.setCellValueFactory(cellData -> cellData.getValue().telephoneProperty());
        historiqueColumn.setCellValueFactory(cellData -> cellData.getValue().historiqueProperty());

        // 2. Charger les données
        loadClients();
    }

    private void loadClients() {
        ClientDAO clientDAO = new ClientDAO();
        clientsTable.setItems(clientDAO.getAllClients());
    }

    @FXML
    private void handleAjouterClient() {
        // Pour l'instant, on ajoute un client de test pour vérifier que ça marche
        ClientDAO dao = new ClientDAO();
        dao.addClient("Jean Dupont", "jean@test.com", "0601020304", "VIP");

        // On recharge la table pour voir le nouveau client
        loadClients();
        System.out.println("Client test ajouté !");
    }
}