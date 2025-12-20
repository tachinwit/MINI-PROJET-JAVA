package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        // On initialise la scène avec le login
        scene = new Scene(loadFXML("view/login"), 1200, 800);
        stage.setTitle("Hotel Management");
        stage.setScene(scene);
        stage.show();
    }

    // Cette méthode permet de changer de vue (Login <-> Dashboard)
    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        // On construit un chemin absolu (commençant par /)
        // Cela correspond à : resources/com/hotel/view/login.fxml
        String path = "/com/hotel/" + fxml + ".fxml";

        // Petit debug pour vérifier si le fichier est trouvé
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