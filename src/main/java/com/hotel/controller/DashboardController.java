package com.hotel.controller;

import com.hotel.App;
import com.hotel.model.Room;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;

import java.io.IOException;

public class DashboardController {

    @FXML private StackPane contentArea;

    // Vues (Nodes)
    @FXML private ScrollPane viewDashboard;
    @FXML private VBox viewRooms;
    @FXML private VBox viewClients;
    @FXML private VBox viewReservations;

    // Widgets Dashboard
    @FXML private Label lblTotalRooms;
    @FXML private Label lblRevenue;
    @FXML private AreaChart<String, Number> revenueChart;
    @FXML private BarChart<String, Number> occupancyChart;

    @FXML
    public void initialize() {
        // 1. Charger les stats mockées (Logique Backend point 4)
        loadStatistics();

        // 2. Afficher Dashboard par défaut
        showView(viewDashboard);
    }

    private void loadStatistics() {
        lblTotalRooms.setText("120");
        lblRevenue.setText("$ 50,230");

        // Mock Graph Data
        XYChart.Series<String, Number> seriesRev = new XYChart.Series<>();
        seriesRev.setName("Revenus");
        seriesRev.getData().add(new XYChart.Data<>("Jan", 4000));
        seriesRev.getData().add(new XYChart.Data<>("Feb", 5500));
        seriesRev.getData().add(new XYChart.Data<>("Mar", 4800));
        revenueChart.getData().add(seriesRev);

        XYChart.Series<String, Number> seriesOcc = new XYChart.Series<>();
        seriesOcc.setName("Occupation");
        seriesOcc.getData().add(new XYChart.Data<>("Lun", 60));
        seriesOcc.getData().add(new XYChart.Data<>("Mar", 75));
        seriesOcc.getData().add(new XYChart.Data<>("Mer", 80));
        occupancyChart.getData().add(seriesOcc);
    }

    // --- Navigation (Gestionnaire de vues) ---

    private void showView(Node viewToShow) {
        // Cache tout
        viewDashboard.setVisible(false);
        viewRooms.setVisible(false);
        viewClients.setVisible(false);
        viewReservations.setVisible(false);

        // Affiche la cible
        viewToShow.setVisible(true);
    }

    @FXML void showDashboard() { showView(viewDashboard); }
    @FXML void showRooms() { showView(viewRooms); loadRoomsData(); }
    @FXML void showClients() { showView(viewClients); }
    @FXML void showReservations() { showView(viewReservations); }
    @FXML void showPayments() { /* TODO */ }

    @FXML
    void handleLogout() throws IOException {
        App.setRoot("login");
    }

    // --- Mock Logique pour les chambres (Point 3) ---
    private void loadRoomsData() {

    }

    public void handleLogin(ActionEvent actionEvent) {
    }
}