package com.hotel.controller;

import com.hotel.dao.DashboardDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.model.Reservation;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML private StackPane contentArea;

    @FXML private Label lblTotalChambres;
    @FXML private Label lblChambresOccupees;
    @FXML private Label lblTauxOccupation;
    @FXML private Label lblRevenuTotal;
    @FXML private Label hotelNameLabel;

    @FXML private AreaChart<String, Number> revenueChart;
    @FXML private VBox recentReservationsList;
    @FXML private TextField searchField;

    private Parent dashboardView;
    private List<Reservation> allRecentReservations;

    @FXML
    public void initialize() {
        if (!contentArea.getChildren().isEmpty()) {
            dashboardView = (Parent) contentArea.getChildren().get(0);
        }
        refreshDashboard();
        setupSearch();
        loadHotelInfo();
    }

    private void refreshDashboard() {
        loadDashboardStats();
        setupRevenueChart();
        loadRecentReservations();
    }

    // --- CORRECTION GRAPHIQUE (Historique Complet) ---
    private void setupRevenueChart() {
        if (revenueChart == null) return;

        revenueChart.getData().clear();
        revenueChart.setAnimated(true);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Evolution Revenus");

        DashboardDAO dao = new DashboardDAO();
        // On appelle la nouvelle méthode qui récupère "12/25", "01/26", etc.
        Map<String, Double> data = dao.getLast12MonthsRevenue();

        if (data.isEmpty()) {
            // Données fictives pour éviter le vide si la base est vide
            series.getData().add(new XYChart.Data<>("Aucune donnée", 0));
        } else {
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
        }

        revenueChart.getData().add(series);
    }

    private void loadDashboardStats() {
        DashboardDAO dao = new DashboardDAO();
        try {
            int total = dao.getTotalRooms();
            int occupied = dao.getOccupiedRooms();
            double revenue = dao.getTotalRevenue();
            double rate = (total > 0) ? ((double) occupied / total) * 100 : 0;

            if (lblTotalChambres != null) lblTotalChambres.setText(String.valueOf(total));
            if (lblChambresOccupees != null) lblChambresOccupees.setText(String.valueOf(occupied));
            if (lblTauxOccupation != null) lblTauxOccupation.setText(String.format("%.0f %%", rate));
            if (lblRevenuTotal != null) lblRevenuTotal.setText(String.format("%.0f €", revenue));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- RESTE DU CODE (Réservations, Navigation...) ---

    private void loadRecentReservations() {
        ReservationDAO reservationDAO = new ReservationDAO();
        allRecentReservations = reservationDAO.getRecentReservations();
        updateReservationList(allRecentReservations);
    }

    private void updateReservationList(List<Reservation> reservations) {
        if (recentReservationsList == null) return;
        recentReservationsList.getChildren().clear();

        if (reservations == null || reservations.isEmpty()) {
            recentReservationsList.getChildren().add(new Label("Aucune réservation."));
            return;
        }

        for (Reservation res : reservations) {
            recentReservationsList.getChildren().add(createReservationItem(res));
        }
    }

    private HBox createReservationItem(Reservation res) {
        HBox item = new HBox(15);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(10));
        item.setStyle("-fx-border-color: #f1f5f9; -fx-border-width: 0 0 1 0;");

        Circle avatar = new Circle(18, Color.web("#e2e8f0"));
        String initialStr = (res.getClientName() != null && !res.getClientName().isEmpty()) ? res.getClientName().substring(0, 1) : "?";
        StackPane icon = new StackPane(avatar, new Label(initialStr));

        VBox info = new VBox(2);
        info.getChildren().addAll(new Label(res.getClientName()), new Label("Chambre " + res.getRoomNumber()));

        VBox meta = new VBox(2);
        meta.setAlignment(Pos.CENTER_RIGHT);
        Label status = new Label(res.getStatut());
        String color = (res.getStatut() != null && res.getStatut().equals("Confirmée")) ? "#10b981" : "#f59e0b";
        status.setStyle("-fx-font-weight: bold; -fx-text-fill: " + color);
        meta.getChildren().addAll(new Label(res.getDateArrivee().toString()), status);

        HBox.setHgrow(info, javafx.scene.layout.Priority.ALWAYS);
        item.getChildren().addAll(icon, info, meta);
        return item;
    }

    private void setupSearch() {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (allRecentReservations == null) return;
                String query = newVal.toLowerCase();
                List<Reservation> filtered = allRecentReservations.stream()
                        .filter(r -> (r.getClientName() != null && r.getClientName().toLowerCase().contains(query)))
                        .collect(Collectors.toList());
                updateReservationList(filtered);
            });
        }
    }

    private void loadHotelInfo() {
        if (hotelNameLabel != null) {
            try { hotelNameLabel.setText(new com.hotel.dao.ConfigDAO().getConfig().nom); } catch (Exception e) {}
        }
    }

    @FXML public void showDashboard() { if (dashboardView != null) { contentArea.getChildren().setAll(dashboardView); refreshDashboard(); } }
    @FXML public void showChambres() { loadView("/com/hotel/view/chambres.fxml"); }
    @FXML public void showClients() { loadView("/com/hotel/view/clients.fxml"); }
    @FXML public void showReservations() { loadView("/com/hotel/view/reservations.fxml"); }
    @FXML public void showPaiements() { loadView("/com/hotel/view/paiements.fxml"); }
    @FXML public void showParametres() { loadView("/com/hotel/view/parametres.fxml"); }
    @FXML public void handleLogout() {
        try {
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/com/hotel/view/login.fxml"))));
            stage.setWidth(600); stage.setHeight(500); stage.centerOnScreen();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadView(String fxml) {
        try { contentArea.getChildren().setAll((Parent) FXMLLoader.load(getClass().getResource(fxml))); }
        catch (IOException e) { e.printStackTrace(); }
    }
}