package com.hotel.controller;

import com.hotel.model.Room;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RoomDialogController {

    @FXML private TextField numeroField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField prixField;
    @FXML private ComboBox<String> statutCombo;

    private Stage dialogStage;
    private Room room;
    private boolean okClicked = false;

    @FXML
    public void initialize() {
        // Remplir les listes déroulantes
        typeCombo.getItems().addAll("Simple", "Double", "Suite", "Deluxe");
        statutCombo.getItems().addAll("Disponible", "Occupée", "Maintenance", "Nettoyage");
        statutCombo.setValue("Disponible"); // Valeur par défaut
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    // Permet de pré-remplir le formulaire si on fait une modification
    public void setRoom(Room room) {
        this.room = room;
        if (room != null) {
            numeroField.setText(room.getNumero());
            typeCombo.setValue(room.getType());
            prixField.setText(String.valueOf(room.getPrix()));
            statutCombo.setValue(room.getEtat());
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    // Récupérer la chambre créée
    public Room getRoom() {
        return room;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            // Création de l'objet Room avec les données
            room = new Room(
                    0, // ID temporaire (sera généré par la BDD)
                    numeroField.getText(),
                    typeCombo.getValue(),
                    Double.parseDouble(prixField.getText()),
                    statutCombo.getValue()
            );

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

        if (numeroField.getText() == null || numeroField.getText().isEmpty()) {
            errorMessage += "Numéro invalide !\n";
        }
        if (typeCombo.getValue() == null) {
            errorMessage += "Type invalide !\n";
        }
        if (prixField.getText() == null || prixField.getText().isEmpty()) {
            errorMessage += "Prix invalide !\n";
        } else {
            try {
                Double.parseDouble(prixField.getText());
            } catch (NumberFormatException e) {
                errorMessage += "Le prix doit être un nombre !\n";
            }
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Champs invalides");
            alert.setHeaderText("Corrigez les erreurs");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}