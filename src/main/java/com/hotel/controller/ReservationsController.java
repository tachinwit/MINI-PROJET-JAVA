package com.hotel.controller;

import com.hotel.dao.UserDAO;
import com.hotel.model.User;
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

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleRegister(ActionEvent event) {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez remplir tous les champs.");
            return;
        }

        // Création de l'utilisateur (Par défaut Admin pour ce projet)
        // Note: On stocke l'email comme username
        User newUser = new User(0, email, "Admin");
        // Si votre modèle User demande le mot de passe dans le constructeur, adaptez la ligne ci-dessus
        // Sinon, on suppose que UserDAO gère le mot de passe passé à part ou via un setter,
        // mais pour simplifier ici, modifions l'appel DAO :

        // On crée un objet temporaire pour passer les infos (adaptez selon votre classe User exact)
        // Ici je triche un peu pour passer les infos au DAO créé à l'étape 1
        User userToSave = new User(0, email, "Admin");
        // Hack: on passe le password via une méthode ou directement au DAO si le modèle User ne l'a pas
        // Pour faire simple avec votre structure actuelle, modifions l'appel DAO :

        if (registerUserDirectly(email, password, "Admin")) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Compte créé ! Veuillez vous connecter.");
            handleBackToLogin(event);
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de créer le compte (Email déjà pris ?).");
        }
    }

    // Méthode helper locale pour correspondre à votre DAO
    private boolean registerUserDirectly(String email, String password, String role) {
        // Cette logique devrait être dans le DAO, mais pour s'adapter à votre code:
        // On utilise le UserDAO modifié à l'étape 1
        return userDAO.register(new com.hotel.model.User(0, email, role) {
            @Override public String getPassword() { return password; } // Astuce si le modèle n'a pas getPassword
        });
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