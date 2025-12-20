package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ReservationsController {

    @FXML private DatePicker dateArriveePicker;
    @FXML private DatePicker dateDepartPicker;
    @FXML private TextField rechercheClientField;

    @FXML private TableView<?> reservationsTable; // Remplacez <?> par <Reservation>

    @FXML private TableColumn<?, Integer> idColumn;
    @FXML private TableColumn<?, String> clientColumn;
    @FXML private TableColumn<?, String> chambreColumn;
    @FXML private TableColumn<?, String> arriveeColumn;
    @FXML private TableColumn<?, String> departColumn;
    @FXML private TableColumn<?, String> statutColumn;
    @FXML private TableColumn<?, String> actionsColumn;

    @FXML
    private void handleNouvelleReservation() {
        System.out.println("Nouvelle Réservation cliquée");
    }
}