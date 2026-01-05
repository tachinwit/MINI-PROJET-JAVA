package com.hotel.controller;

import com.hotel.dao.UserDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleRegister(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();
        String username = nameField.getText(); // On utilise le champ Nom comme Username

        if (email.isEmpty() || password.isEmpty() || username.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Tous les champs sont obligatoires.");
            return;
        }

        // CORRECTION ICI : "register" n'existe pas, on utilise "addUserComplete"
        // On passe les 4 paramètres attendus par UserDAO : username, email, password, role
        if (userDAO.addUserComplete(username, email, password, "Admin")) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Compte créé ! Veuillez vous connecter.");
            handleBackToLogin(event);
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Echec de l'inscription (Email ou Nom déjà utilisé ?).");
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotel/view/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // On s'assure que la taille reste 600x500
            stage.setWidth(600);
            stage.setHeight(500);
            stage.centerOnScreen();

            stage.setTitle("Connexion");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur Navigation", "Impossible de charger la vue Login.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}