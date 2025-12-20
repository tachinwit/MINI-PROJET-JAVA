package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClientsController {

    @FXML private TextField rechercheField;
    @FXML private TableView<?> clientsTable; // Remplacez <?> par <Client> quand vous aurez le modèle

    @FXML private TableColumn<?, Integer> idColumn;
    @FXML private TableColumn<?, String> nomCompletColumn;
    @FXML private TableColumn<?, String> emailColumn;
    @FXML private TableColumn<?, String> telephoneColumn;
    @FXML private TableColumn<?, String> historiqueColumn;
    @FXML private TableColumn<?, String> actionsColumn;

    @FXML
    public void initialize() {
        System.out.println("Vue Clients chargée");
    }

    @FXML
    private void handleAjouterClient() {
        System.out.println("Bouton Ajouter Client cliqué");
    }
}