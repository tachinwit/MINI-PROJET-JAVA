package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ParametresController {

    // Tabs (Boutons simulant des onglets)
    @FXML private Button profilTab;
    @FXML private Button employesTab;
    @FXML private Button configTab;

    // Section Profil
    @FXML private PasswordField nouveauMotDePasseField;

    // Section Employés
    @FXML private TableView<?> employesTable;
    @FXML private TableColumn<?, String> emailColumn;
    @FXML private TableColumn<?, String> roleColumn;

    // Section Config
    @FXML private TextField taxesField;
    @FXML private TextField nomHotelField;

    @FXML
    private void handleUpdatePassword() {
        System.out.println("Mise à jour du mot de passe...");
    }

    // Ajoutez ici la logique pour changer d'onglet (visibilité des VBox) si nécessaire
}