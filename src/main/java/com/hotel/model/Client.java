package com.hotel.model;

import javafx.beans.property.*;

public class Client {
    private final IntegerProperty id;
    private final StringProperty nomComplet;
    private final StringProperty email;
    private final StringProperty telephone;
    private final StringProperty historique;

    public Client(int id, String nomComplet, String email, String telephone, String historique) {
        this.id = new SimpleIntegerProperty(id);
        this.nomComplet = new SimpleStringProperty(nomComplet);
        this.email = new SimpleStringProperty(email);
        this.telephone = new SimpleStringProperty(telephone);
        this.historique = new SimpleStringProperty(historique);
    }

    // Getters pour JavaFX (Obligatoires pour la TableView)
    public IntegerProperty idProperty() { return id; }
    public StringProperty nomCompletProperty() { return nomComplet; }
    public StringProperty emailProperty() { return email; }
    public StringProperty telephoneProperty() { return telephone; }
    public StringProperty historiqueProperty() { return historique; }
}