package com.hotel.controller;

import com.hotel.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class UserDialogController {

    // IDs FXML
    @FXML private Label titleLabel; // Pour changer le titre
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ChoiceBox<String> roleChoiceBox;
    @FXML private Button okButton; // Pour changer le texte du bouton

    private Stage dialogStage;
    private boolean okClicked = false;
    private UserDataResult result;
    private User existingUser; // L'utilisateur qu'on modifie (null si création)

    @FXML
    public void initialize() {
        // Initialisation de la liste des rôles
        if (roleChoiceBox.getItems().isEmpty()) {
            roleChoiceBox.getItems().addAll("Receptionniste", "Admin");
        }
        roleChoiceBox.getSelectionModel().selectFirst();
    }

    // --- C'EST ICI QUE LA MAGIE OPÈRE ---
    public void initData(User user) {
        this.existingUser = user;

        if (user != null) {
            // MODE MODIFICATION
            if (titleLabel != null) titleLabel.setText("Modifier Employé");
            if (okButton != null) okButton.setText("Enregistrer");

            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
            roleChoiceBox.setValue(user.getRole());

            // Astuce : On change le placeholder pour dire que le mot de passe est optionnel
            passwordField.setPromptText("Laisser vide pour ne pas changer");
        }
    }

    public void setDialogStage(Stage dialogStage) { this.dialogStage = dialogStage; }
    public boolean isOkClicked() { return okClicked; }
    public UserDataResult getResult() { return result; }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            result = new UserDataResult(
                    usernameField.getText(),
                    emailField.getText(),
                    passwordField.getText(),
                    roleChoiceBox.getValue()
            );
            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML private void handleCancel() { dialogStage.close(); }

    private boolean isInputValid() {
        String errorMessage = "";

        if (usernameField.getText() == null || usernameField.getText().trim().isEmpty()) {
            errorMessage += "Nom d'utilisateur invalide\n";
        }
        if (emailField.getText() == null || emailField.getText().trim().isEmpty()) {
            errorMessage += "Email invalide\n";
        }

        // Si c'est une création, le mot de passe est OBLIGATOIRE
        // Si c'est une modification, le mot de passe est OPTIONNEL (vide = inchangé)
        if (existingUser == null && (passwordField.getText() == null || passwordField.getText().isEmpty())) {
            errorMessage += "Mot de passe obligatoire pour un nouveau compte\n";
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Champs invalides");
            alert.setHeaderText("Corrigez les erreurs :");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }

    public static class UserDataResult {
        public String user; public String email; public String pass; public String role;
        public UserDataResult(String u, String e, String p, String r) {
            this.user = u; this.email = e; this.pass = p; this.role = r;
        }
    }
}