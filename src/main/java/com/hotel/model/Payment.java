package com.hotel.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Payment {
    private final IntegerProperty id;
    private final IntegerProperty reservationId;
    private final ObjectProperty<LocalDate> date;
    private final DoubleProperty montant;
    private final StringProperty methode; // Espèces, Carte, Virement...

    // Propriété pour l'affichage dans le tableau (Nom du client lié à la réservation)
    private final StringProperty clientName;

    public Payment(int id, int reservationId, LocalDate date, double montant, String methode, String clientName) {
        this.id = new SimpleIntegerProperty(id);
        this.reservationId = new SimpleIntegerProperty(reservationId);
        this.date = new SimpleObjectProperty<>(date);
        this.montant = new SimpleDoubleProperty(montant);
        this.methode = new SimpleStringProperty(methode);
        this.clientName = new SimpleStringProperty(clientName);
    }

    // --- Getters ---
    public int getId() { return id.get(); }
    public int getReservationId() { return reservationId.get(); }
    public LocalDate getDate() { return date.get(); }
    public double getMontant() { return montant.get(); }
    public String getMethode() { return methode.get(); }
    public String getClientName() { return clientName.get(); }

    // --- JavaFX Properties ---
    public IntegerProperty idProperty() { return id; }
    public ObjectProperty<LocalDate> dateProperty() { return date; }
    public DoubleProperty montantProperty() { return montant; }
    public StringProperty methodeProperty() { return methode; }
    public StringProperty clientNameProperty() { return clientName; }
}