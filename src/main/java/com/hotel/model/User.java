package com.hotel.model;

import javafx.beans.property.*;

public class User {
    private final IntegerProperty id;
    private final StringProperty username;
    private final StringProperty email; // AJOUT
    private final StringProperty role;

    public User(int id, String username, String email, String role) { // Constructeur mis à jour
        this.id = new SimpleIntegerProperty(id);
        this.username = new SimpleStringProperty(username);
        this.email = new SimpleStringProperty(email); // AJOUT
        this.role = new SimpleStringProperty(role);
    }

    public int getId() { return id.get(); }
    public String getUsername() { return username.get(); }
    public String getEmail() { return email.get(); } // AJOUT
    public String getRole() { return role.get(); }

    public StringProperty usernameProperty() { return username; }
    public StringProperty emailProperty() { return email; } // AJOUT
    public StringProperty roleProperty() { return role; }
}