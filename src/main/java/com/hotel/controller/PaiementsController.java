package com.hotel.controller;

import com.hotel.dao.PaymentDAO;
import com.hotel.model.Payment;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.io.IOException;
import java.time.LocalDate;

public class PaiementsController {

    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Integer> idColumn;
    @FXML private TableColumn<Payment, LocalDate> dateColumn;
    @FXML private TableColumn<Payment, String> clientColumn;
    @FXML private TableColumn<Payment, Double> montantColumn;
    @FXML private TableColumn<Payment, String> methodeColumn;

    private PaymentDAO paymentDAO;

    @FXML
    public void initialize() {
        paymentDAO = new PaymentDAO();

        // Liaison des colonnes
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        montantColumn.setCellValueFactory(new PropertyValueFactory<>("montant"));
        methodeColumn.setCellValueFactory(new PropertyValueFactory<>("methode"));

        loadPayments();
    }

    private void loadPayments() {
        ObservableList<Payment> list = paymentDAO.getAllPayments();
        paymentsTable.setItems(list);
    }

    @FXML
    public void handleNouveauPaiement() {
        System.out.println("Ouvrir dialogue nouveau paiement (Prochaine étape)");
        // TODO: Ouvrir la fenêtre de dialogue
    }

    // --- Navigation ---
    @FXML public void showDashboard() throws IOException { com.hotel.App.setRoot("view/dashboard"); }
    @FXML public void showRooms() throws IOException { com.hotel.App.setRoot("view/chambres"); }
    @FXML public void showClients() throws IOException { com.hotel.App.setRoot("view/clients"); }
    @FXML public void showReservations() throws IOException { com.hotel.App.setRoot("view/reservations"); }
    @FXML public void showParametres() throws IOException { com.hotel.App.setRoot("view/parametres"); }
    @FXML public void handleLogout() throws IOException { com.hotel.App.setRoot("view/login"); }
}