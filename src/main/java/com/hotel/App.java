package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Chargement du FXML de login
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("view/login.fxml"));

        Scene scene = new Scene(fxmlLoader.load(), 1200, 800);

        // Titre de la fenêtre
        stage.setTitle("Hotel Management - Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}