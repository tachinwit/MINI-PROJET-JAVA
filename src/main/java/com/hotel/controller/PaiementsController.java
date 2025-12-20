package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class PaiementsController {

    @FXML private TableView<?> paymentsTable; // Remplacez <?> par <Paiement>
    @FXML private TableColumn<?, Integer> idColumn;
    @FXML private TableColumn<?, String> clientColumn;
    @FXML private TableColumn<?, Double> montantColumn;
    @FXML private TableColumn<?, String> methodeColumn;
    @FXML private TableColumn<?, String> dateColumn;

    @FXML private TextField montantField;
    @FXML private ChoiceBox<String> methodeChoiceBox;

    @FXML
    public void initialize() {
        // Initialisation éventuelle de la ChoiceBox si pas fait dans le FXML
    }

    @FXML
    private void handleEnregistrerPaiement() {
        System.out.println("Enregistrement du paiement : " + montantField.getText());
    }

    @FXML
    private void handleGenererFacture() {
        System.out.println("Génération de facture...");
    }
}