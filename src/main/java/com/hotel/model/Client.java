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

    // --- Getters classiques (Nécessaires pour le DAO) ---
    public int getId() { return id.get(); }
    public String getNomComplet() { return nomComplet.get(); }
    public String getEmail() { return email.get(); }
    public String getTelephone() { return telephone.get(); }
    public String getHistorique() { return historique.get(); }

    // --- Setters (Pour la modification) ---
    public void setNomComplet(String nom) { this.nomComplet.set(nom); }
    public void setEmail(String email) { this.email.set(email); }
    public void setTelephone(String tel) { this.telephone.set(tel); }
    public void setHistorique(String hist) { this.historique.set(hist); }

    // --- Propriétés JavaFX (Pour le TableView) ---
    public IntegerProperty idProperty() { return id; }
    public StringProperty nomCompletProperty() { return nomComplet; }
    public StringProperty emailProperty() { return email; }
    public StringProperty telephoneProperty() { return telephone; }
    public StringProperty historiqueProperty() { return historique; }
}