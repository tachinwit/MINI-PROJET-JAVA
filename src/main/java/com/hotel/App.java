package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import com.hotel.util.DatabaseSeeder;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("view/login.fxml"));
        Parent root = fxmlLoader.load();

        // CORRECTION ICI :
        // Option A : Définir une taille assez large (Largeur, Hauteur)
        // Puisque votre sidebar fait 500px min, il faut une largeur totale d'au moins 900px
        Scene scene = new Scene(root, 1000, 650);

        // Option B (Alternative) : Ne pas mettre de taille et laisser le contenu décider
        // Scene scene = new Scene(root);

        stage.setTitle("Hotel Admin - Login");

        // IMPORTANT : Empêcher de trop rétrécir la fenêtre
        stage.setMinWidth(900);
        stage.setMinHeight(600);

        stage.setScene(scene);
        stage.show();
    }
    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/com/hotel/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}