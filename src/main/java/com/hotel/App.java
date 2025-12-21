package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import com.hotel.util.DatabaseSeeder; // Import du Seeder

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        // 1. Lancer le seeder au démarrage pour créer l'admin si nécessaire
        DatabaseSeeder.seed();

        // 2. Initialiser la scène
        scene = new Scene(loadFXML("view/login"), 1200, 800);
        stage.setTitle("Hotel Management");
        stage.setScene(scene);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        String path = "/com/hotel/" + fxml + ".fxml";
        if (App.class.getResource(path) == null) {
            throw new IOException("Fichier FXML introuvable : " + path);
        }
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(path));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}