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

    // Champs supplémentaires pour l'affichage (JOIN)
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

    // --- Getters ---
    public int getId() { return id.get(); }
    public int getClientId() { return clientId.get(); }
    public int getRoomId() { return roomId.get(); }
    public LocalDate getDateArrivee() { return dateArrivee.get(); }
    public LocalDate getDateDepart() { return dateDepart.get(); }
    public String getStatut() { return statut.get(); }
    public String getClientName() { return clientName.get(); }
    public String getRoomNumber() { return roomNumber.get(); }

    // --- Properties pour JavaFX ---
    public IntegerProperty idProperty() { return id; }
    public ObjectProperty<LocalDate> dateArriveeProperty() { return dateArrivee; }
    public ObjectProperty<LocalDate> dateDepartProperty() { return dateDepart; }
    public StringProperty statutProperty() { return statut; }
    public StringProperty clientNameProperty() { return clientName; }
    public StringProperty roomNumberProperty() { return roomNumber; }
}