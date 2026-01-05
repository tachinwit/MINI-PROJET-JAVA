package com.hotel.controller;

import com.hotel.model.Room;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox; // <-- Utiliser ComboBox (comme dans le FXML)
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RoomDialogController {

    @FXML private TextField numeroField;

    // CORRECTION : Le nom doit être identique à fx:id="typeCombo" du FXML
    @FXML private ComboBox<String> typeCombo;

    @FXML private TextField prixField;

    // CORRECTION : Le nom doit être identique à fx:id="statutCombo" du FXML
    @FXML private ComboBox<String> statutCombo;

    private Stage dialogStage;
    private Room room;
    private boolean okClicked = false;
    private int currentId = 0; // Pour garder l'ID lors de l'édition

    @FXML
    public void initialize() {
        // On remplit les listes ici car elles sont vides dans le FXML
        if (typeCombo.getItems().isEmpty()) {
            typeCombo.getItems().addAll("Simple", "Double", "Suite", "Luxe");
        }
        if (statutCombo.getItems().isEmpty()) {
            statutCombo.getItems().addAll("Disponible", "Occupée", "Nettoyage", "Maintenance");
        }

        // Valeurs par défaut
        typeCombo.getSelectionModel().selectFirst();
        statutCombo.getSelectionModel().selectFirst();
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setRoom(Room room) {
        this.room = room;
        if (room != null) {
            this.currentId = room.getId(); // Sauvegarde de l'ID
            numeroField.setText(room.getNumero());
            prixField.setText(String.valueOf(room.getPrix()));

            // On utilise les nouveaux noms
            typeCombo.setValue(room.getType());
            statutCombo.setValue(room.getEtat());
        } else {
            this.currentId = 0;
        }
    }

    public boolean isOkClicked() { return okClicked; }

    public Room getRoom() {
        return new Room(
                currentId, // On renvoie le bon ID
                numeroField.getText(),
                typeCombo.getValue(),   // Valeur du ComboBox
                Double.parseDouble(prixField.getText()),
                statutCombo.getValue()  // Valeur du ComboBox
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

        if (numeroField.getText() == null || numeroField.getText().trim().isEmpty()) {
            errorMessage += "Numéro de chambre invalide !\n";
        }

        if (prixField.getText() == null || prixField.getText().trim().isEmpty()) {
            errorMessage += "Prix invalide !\n";
        } else {
            try {
                Double.parseDouble(prixField.getText());
            } catch (NumberFormatException e) {
                errorMessage += "Le prix doit être un nombre valide (ex: 80.5) !\n";
            }
        }

        if (errorMessage.isEmpty()) {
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