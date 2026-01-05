package com.hotel.controller;

import com.hotel.model.Client;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClientDialogController {

    @FXML private TextField nomField;
    @FXML private TextField emailField;

    // CORRECTION ICI : Le nom doit être identique à fx:id="telField" du FXML
    @FXML private TextField telField;

    @FXML private TextArea historiqueArea;

    private Stage dialogStage;
    private boolean okClicked = false;
    private int currentId = 0;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setClient(Client client) {
        if (client != null) {
            this.currentId = client.getId();
            nomField.setText(client.getNomComplet());
            emailField.setText(client.getEmail());

            // Utilisation du nouveau nom correct
            telField.setText(client.getTelephone());

            historiqueArea.setText(client.getHistorique());
        } else {
            this.currentId = 0; // Nouveau client
            nomField.setText("");
            emailField.setText("");
            telField.setText(""); // Reset champ téléphone
            historiqueArea.setText("");
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    public Client getClient() {
        return new Client(
                currentId,
                nomField.getText(),
                emailField.getText(),
                telField.getText(), // Récupération via le bon champ
                historiqueArea.getText()
        );
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (nomField.getText() == null || nomField.getText().trim().isEmpty()) {
            errorMessage += "Nom invalide !\n";
        }
        if (emailField.getText() == null || emailField.getText().trim().isEmpty()) {
            errorMessage += "Email invalide !\n";
        }
        // Optionnel : Ajouter validation téléphone si besoin

        if (errorMessage.length() == 0) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Champs Invalides");
            alert.setHeaderText("Veuillez corriger les champs invalides");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}