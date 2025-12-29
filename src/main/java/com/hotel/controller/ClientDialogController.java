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
    @FXML private TextField telField;
    @FXML private TextArea historiqueArea;

    private Stage dialogStage;
    private Client client;
    private boolean okClicked = false;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    // Pré-remplir le formulaire (Modification)
    public void setClient(Client client) {
        this.client = client;
        if (client != null) {
            nomField.setText(client.getNomComplet());
            emailField.setText(client.getEmail());
            telField.setText(client.getTelephone());
            historiqueArea.setText(client.getHistorique());
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    // Récupérer les données saisies
    public Client getClient() {
        // Si on modifie un client existant, on garde son ID
        int id = (client != null) ? client.getId() : 0;

        return new Client(
                id,
                nomField.getText(),
                emailField.getText(),
                telField.getText(),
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

        if (nomField.getText() == null || nomField.getText().isEmpty()) {
            errorMessage += "Nom invalide !\n";
        }
        if (emailField.getText() == null || emailField.getText().isEmpty()) {
            errorMessage += "Email invalide !\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Erreur");
            alert.setHeaderText("Champs invalides");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}