package com.hotel.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();

        // Simulation simple pour tester (sans base de données pour l'instant)
        if ("admin".equals(email) && "admin".equals(password)) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Connexion réussie !");
            System.out.println("Login OK. Vers le Dashboard...");
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Email ou mot de passe incorrect.");
        }
    }

    @FXML
    private void handleRegister() {
        System.out.println("Clic sur Inscription (Non implémenté)");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}