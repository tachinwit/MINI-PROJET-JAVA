package com.hotel.controller;

import com.hotel.dao.DashboardDAO;
import com.hotel.dao.ReservationDAO; // Import ajouté
import com.hotel.model.Reservation;  // Import ajouté
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;          // Import ajouté
import javafx.scene.Parent;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import java.io.IOException;
import java.net.URL;
import java.util.List;

public class DashboardController {

    @FXML private StackPane contentArea;

    // Labels statistiques
    @FXML private Label lblTotalChambres;
    @FXML private Label lblChambresOccupees;
    @FXML private Label lblTauxOccupation;
    @FXML private Label lblRevenuTotal;

    // Graphique & Liste
    @FXML private AreaChart<String, Number> revenueChart;
    @FXML private VBox recentReservationsList;

    private Parent dashboardView;

    @FXML
    public void initialize() {
        if (!contentArea.getChildren().isEmpty()) {
            dashboardView = (Parent) contentArea.getChildren().get(0);
        }
        loadDashboardStats();
        setupRevenueChart();
        loadRecentReservations(); // Appel de la méthode dynamique
    }

    private void loadDashboardStats() {
        DashboardDAO dao = new DashboardDAO();
        int total = dao.getTotalRooms();
        int occupied = dao.getOccupiedRooms();
        double revenue = dao.getTotalRevenue();
        double rate = (total > 0) ? ((double) occupied / total) * 100 : 0;

        lblTotalChambres.setText(String.valueOf(total));
        lblChambresOccupees.setText(String.valueOf(occupied));
        lblTauxOccupation.setText(String.format("%.1f %%", rate));
        lblRevenuTotal.setText(String.format("%.2f €", revenue));
    }

    private void setupRevenueChart() {
        revenueChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenu Mensuel");
        // Données factices pour l'exemple (à remplacer plus tard par SQL)
        series.getData().add(new XYChart.Data<>("Jan", 12000));
        series.getData().add(new XYChart.Data<>("Fév", 15000));
        series.getData().add(new XYChart.Data<>("Mar", 11000));
        series.getData().add(new XYChart.Data<>("Avr", 18000));
        revenueChart.getData().add(series);
    }

    // --- C'est ici que ça change ---
    private void loadRecentReservations() {
        ReservationDAO reservationDAO = new ReservationDAO();
        List<Reservation> recentList = reservationDAO.getRecentReservations();

        // On vide la liste "en dur" du FXML pour mettre les vraies données
        recentReservationsList.getChildren().clear();

        if (recentList.isEmpty()) {
            Label emptyLabel = new Label("Aucune réservation récente.");
            emptyLabel.setStyle("-fx-text-fill: #6c7293; -fx-padding: 10;");
            recentReservationsList.getChildren().add(emptyLabel);
        } else {
            for (Reservation res : recentList) {
                recentReservationsList.getChildren().add(createReservationItem(res));
            }
        }
    }

    // Crée une ligne (HBox) pour chaque réservation
    private HBox createReservationItem(Reservation res) {
        HBox item = new HBox();
        item.setAlignment(Pos.CENTER_LEFT);
        item.getStyleClass().add("recent-item");
        item.setSpacing(10);
        item.setPadding(new Insets(10, 0, 10, 0));

        // Cercle (Avatar)
        Circle avatar = new Circle(20);
        avatar.setFill(javafx.scene.paint.Color.web("#e2e8f0"));

        // Colonne Nom + Chambre
        VBox infoBox = new VBox(2);
        HBox.setHgrow(infoBox, javafx.scene.layout.Priority.ALWAYS);

        Label nameLabel = new Label(res.clientNameProperty().get());
        nameLabel.setStyle("-fx-font-weight: bold;");

        Label roomLabel = new Label("Chambre " + res.roomNumberProperty().get());
        roomLabel.setStyle("-fx-text-fill: #6c7293; -fx-font-size: 12px;");

        infoBox.getChildren().addAll(nameLabel, roomLabel);

        // Colonne Date + Statut
        VBox statusBox = new VBox(2);
        statusBox.setAlignment(Pos.CENTER_RIGHT);

        Label dateLabel = new Label(res.dateArriveeProperty().get().toString());
        dateLabel.setStyle("-fx-text-fill: #6c7293; -fx-font-size: 11px;");

        Label statusLabel = new Label(res.getStatut());
        String color = switch (res.getStatut()) {
            case "Confirmée" -> "#2ed573";
            case "En attente" -> "#eab308";
            case "Annulée" -> "#ff4757";
            default -> "#6c7293";
        };
        statusLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        statusBox.getChildren().addAll(dateLabel, statusLabel);

        item.getChildren().addAll(avatar, infoBox, statusBox);
        return item;
    }

    // --- Navigation ---

    @FXML
    public void showDashboard() {
        if (dashboardView != null) {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(dashboardView);
            loadDashboardStats();
            setupRevenueChart();
            loadRecentReservations(); // Rafraîchir aussi la liste
        }
    }

    @FXML public void showRooms() { loadView("/com/hotel/view/chambres.fxml"); }
    @FXML public void showClients() { loadView("/com/hotel/view/clients.fxml"); }
    @FXML public void showReservations() { loadView("/com/hotel/view/reservations.fxml"); }
    @FXML public void showPayments() { loadView("/com/hotel/view/paiements.fxml"); }
    @FXML public void showParametres() { loadView("/com/hotel/view/parametres.fxml"); }

    private void loadView(String fxmlPath) {
        try {
            URL url = getClass().getResource(fxmlPath);
            if (url == null) {
                System.err.println("ERREUR FXML : " + fxmlPath);
                return;
            }
            Parent view = FXMLLoader.load(url);
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleLogout() throws IOException {
        com.hotel.App.setRoot("view/login");
    }
}