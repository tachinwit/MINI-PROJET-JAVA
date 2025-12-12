package com.hotel.model;

import javafx.beans.property.*;

public class Room {
    private final IntegerProperty id;
    private final StringProperty number;
    private final StringProperty type;
    private final DoubleProperty price;
    private final StringProperty status;

    public Room(int id, String number, String type, double price, String status) {
        this.id = new SimpleIntegerProperty(id);
        this.number = new SimpleStringProperty(number);
        this.type = new SimpleStringProperty(type);
        this.price = new SimpleDoubleProperty(price);
        this.status = new SimpleStringProperty(status);
    }

    // Getters JavaFX Properties (pour TableView)
    public IntegerProperty idProperty() { return id; }
    public StringProperty numberProperty() { return number; }
    public StringProperty typeProperty() { return type; }
    public DoubleProperty priceProperty() { return price; }
    public StringProperty statusProperty() { return status; }
}