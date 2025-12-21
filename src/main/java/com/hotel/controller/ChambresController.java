package com.hotel.controller;

import com.hotel.model.Room;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;

public class ChambresController {

    @FXML private TextField rechercheField;
    @FXML private ChoiceBox<String> filtreChoiceBox;
    @FXML private TableView<Room> roomsTable;

    // Colonnes
    @FXML private TableColumn<Room, Integer> idColumn;
    @FXML private TableColumn<Room, String> numeroColumn;
    @FXML private TableColumn<Room, String> typeColumn;
    @FXML private TableColumn<Room, Double> prixColumn;
    @FXML private TableColumn<Room, String> statutColumn;
    @FXML private TableColumn<Room, String> actionsColumn;

    // Ajoutez ces imports en haut de ChambresController.java
    @FXML
    public void initialize() {
        // 1. Configuration des colonnes (déjà présent)
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        numeroColumn.setCellValueFactory(cellData -> cellData.getValue().numberProperty());
        typeColumn.setCellValueFactory(cellData -> cellData.getValue().typeProperty());
        prixColumn.setCellValueFactory(cellData -> cellData.getValue().priceProperty().asObject());
        statutColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

        // 2. Chargement des données (NOUVEAU)
        try {
            RoomDAO roomDAO = new RoomDAO();
            roomsTable.setItems(roomDAO.getAllRooms());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement des chambres : " + e.getMessage());
        }
    }

    @FXML
    private void handleAjouterChambre() {
        System.out.println("Ajouter une chambre");
        // Logique d'ouverture de dialogue ici
    }
}