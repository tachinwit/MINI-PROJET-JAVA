package com.hotel.controller;

import com.hotel.dao.UserDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;

public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleRegister(ActionEvent event) {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez remplir tous les champs.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        if (userDAO.registerUser(name, email, password)) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Compte créé avec succès !");
            handleBackToLogin(null); // Retour au login automatique
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de créer le compte (l'email existe peut-être déjà).");
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            com.hotel.App.setRoot("view/login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}