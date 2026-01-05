package com.hotel.controller;

import com.hotel.dao.PaymentDAO;
import com.hotel.model.Payment;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class PaiementsController {

    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Integer> idColumn;
    @FXML private TableColumn<Payment, String> clientColumn;
    @FXML private TableColumn<Payment, Double> montantColumn;
    @FXML private TableColumn<Payment, String> methodeColumn;
    @FXML private TableColumn<Payment, LocalDate> dateColumn;
    @FXML private TableColumn<Payment, Void> actionsColumn;

    private PaymentDAO paymentDAO;

    @FXML
    public void initialize() {
        paymentDAO = new PaymentDAO();

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        montantColumn.setCellValueFactory(new PropertyValueFactory<>("montant"));
        methodeColumn.setCellValueFactory(new PropertyValueFactory<>("methode"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

        setupActionsColumn();
        loadPayments();
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");
            private final Button factureBtn = new Button("Facture");
            private final HBox pane = new HBox(10, factureBtn, deleteBtn);

            {
                deleteBtn.setStyle("-fx-background-color: #d9c993; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 11px;");
                factureBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 11px;");

                deleteBtn.setOnAction(event -> {
                    Payment p = getTableView().getItems().get(getIndex());
                    if (confirmDelete(p)) {
                        paymentDAO.deletePayment(p.getId());
                        loadPayments();
                    }
                });

                factureBtn.setOnAction(event -> showFacture(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    // --- OUVRIR LE DIALOGUE PAIEMENT ---
    @FXML
    public void handleNouveauPaiement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotel/view/payment_dialog.fxml"));
            Region page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Enregistrer un Paiement");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(paymentsTable.getScene().getWindow());
            dialogStage.setScene(new Scene(page));

            PaymentDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                PaymentDialogController.PaymentDataResult data = controller.getResult();
                boolean success = paymentDAO.addPayment(data.resId, data.montant, data.methode, java.sql.Date.valueOf(LocalDate.now()));

                if (success) {
                    loadPayments();
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Succès");
                    alert.setContentText("Paiement enregistré !");
                    alert.showAndWait();
                } else {
                    // CORRECTION ICI
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Erreur");
                    alert.setHeaderText(null);
                    alert.setContentText("ID Réservation introuvable.");
                    alert.showAndWait();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadPayments() {
        paymentsTable.setItems(paymentDAO.getAllPayments());
    }

    private boolean confirmDelete(Payment p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer le paiement de " + p.getMontant() + "€ ?", ButtonType.YES, ButtonType.NO);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void showFacture(Payment p) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Facture");
        alert.setHeaderText("Facture Simplifiée");
        alert.setContentText(
                "Client : " + p.getClientName() + "\n" +
                        "Montant : " + p.getMontant() + " €\n" +
                        "Méthode : " + p.getMethode() + "\n" +
                        "Date : " + p.getDate()
        );
        alert.showAndWait();
    }
}