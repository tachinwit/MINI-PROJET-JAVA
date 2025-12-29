package com.hotel.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Reservation {
    private final IntegerProperty id;
    private final IntegerProperty clientId;
    private final IntegerProperty roomId;
    private final ObjectProperty<LocalDate> dateArrivee;
    private final ObjectProperty<LocalDate> dateDepart;
    private final StringProperty statut;

    // Champs pour l'affichage (récupérés via les jointures SQL)
    private final StringProperty clientName;
    private final StringProperty roomNumber;

    public Reservation(int id, int clientId, int roomId, LocalDate dateArrivee, LocalDate dateDepart, String statut, String clientName, String roomNumber) {
        this.id = new SimpleIntegerProperty(id);
        this.clientId = new SimpleIntegerProperty(clientId);
        this.roomId = new SimpleIntegerProperty(roomId);
        this.dateArrivee = new SimpleObjectProperty<>(dateArrivee);
        this.dateDepart = new SimpleObjectProperty<>(dateDepart);
        this.statut = new SimpleStringProperty(statut);
        this.clientName = new SimpleStringProperty(clientName);
        this.roomNumber = new SimpleStringProperty(roomNumber);
    }

    // Getters JavaFX (utilisés par le contrôleur)
    public IntegerProperty idProperty() { return id; }
    public StringProperty clientNameProperty() { return clientName; }
    public StringProperty roomNumberProperty() { return roomNumber; }
    public ObjectProperty<LocalDate> dateArriveeProperty() { return dateArrivee; }
    public String getStatut() { return statut.get(); }
}