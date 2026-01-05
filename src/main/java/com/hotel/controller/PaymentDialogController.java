package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PaymentDialogController {

    @FXML private TextField reservationIdField;
    @FXML private TextField montantField;
    @FXML private ChoiceBox<String> methodeChoiceBox;

    private Stage dialogStage;
    private boolean okClicked = false;
    private PaymentDataResult result;

    @FXML
    public void initialize() {
        if (methodeChoiceBox.getItems().isEmpty()) {
            methodeChoiceBox.getItems().addAll("Carte Bancaire", "Espèces", "Virement", "Chèque");
        }
        methodeChoiceBox.getSelectionModel().selectFirst();
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    public PaymentDataResult getResult() {
        return result;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            result = new PaymentDataResult(
                    Integer.parseInt(reservationIdField.getText()),
                    Double.parseDouble(montantField.getText()),
                    methodeChoiceBox.getValue()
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

        if (reservationIdField.getText() == null || reservationIdField.getText().isEmpty()) {
            errorMessage += "ID Réservation requis !\n";
        } else {
            try {
                Integer.parseInt(reservationIdField.getText());
            } catch (NumberFormatException e) {
                errorMessage += "L'ID Réservation doit être un entier !\n";
            }
        }

        if (montantField.getText() == null || montantField.getText().isEmpty()) {
            errorMessage += "Montant requis !\n";
        } else {
            try {
                Double.parseDouble(montantField.getText());
            } catch (NumberFormatException e) {
                errorMessage += "Montant invalide !\n";
            }
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Erreur");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }

    // Classe interne pour transporter les données
    public static class PaymentDataResult {
        public int resId;
        public double montant;
        public String methode;
        public PaymentDataResult(int r, double m, String me) {
            this.resId = r;
            this.montant = m;
            this.methode = me;
        }
    }
}