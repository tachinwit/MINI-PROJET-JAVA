package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import java.io.IOException;
import java.net.URL;

public class DashboardController {

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {
        // Charger la vue d'accueil par défaut (si vous en avez une, sinon Chambres)
        // showRooms();
    }

    private void loadView(String fxmlPath) {
        try {
            URL url = getClass().getResource(fxmlPath);
            if (url == null) {
                System.err.println("ERREUR: Fichier FXML introuvable -> " + fxmlPath);
                return;
            }
            Parent view = FXMLLoader.load(url);
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de la vue : " + e.getMessage());
        }
    }

    // --- Méthodes de Navigation (à lier dans dashboard.fxml) ---

    @FXML public void showDashboard() {
        // Si vous créez un fichier home.fxml, chargez-le ici.
        // Pour l'instant, on peut recharger le dashboard ou afficher un texte
        System.out.println("Afficher Dashboard Home");
    }

    @FXML public void showRooms() { loadView("/com/hotel/view/chambres.fxml"); }
    @FXML public void showClients() { loadView("/com/hotel/view/clients.fxml"); }
    @FXML public void showReservations() { loadView("/com/hotel/view/reservations.fxml"); }
    @FXML public void showPayments() { loadView("/com/hotel/view/paiements.fxml"); }
    @FXML public void showParametres() { loadView("/com/hotel/view/parametres.fxml"); }

    @FXML
    public void handleLogout() {
        try {
            com.hotel.App.setRoot("view/login"); // Assurez-vous que le chemin est correct dans App.java
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}