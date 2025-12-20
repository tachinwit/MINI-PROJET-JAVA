package com.hotel.controller;

import com.hotel.model.Room;
import javafx.fxml.FXML;
import javafx.scene.control.*;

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

    @FXML
    public void initialize() {
        // Initialisation des colonnes (nécessite que Room.java ait les Property correspondantes)
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        numeroColumn.setCellValueFactory(cellData -> cellData.getValue().numberProperty());
        typeColumn.setCellValueFactory(cellData -> cellData.getValue().typeProperty());
        prixColumn.setCellValueFactory(cellData -> cellData.getValue().priceProperty().asObject());
        statutColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

        // TODO: Charger les données dans roomsTable.setItems(...)
    }

    @FXML
    private void handleAjouterChambre() {
        System.out.println("Ajouter une chambre");
        // Logique d'ouverture de dialogue ici
    }
}