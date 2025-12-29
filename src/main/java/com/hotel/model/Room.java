package com.hotel.model;

import javafx.beans.property.*;

public class Room {
    // On utilise les noms français pour correspondre à la BDD et au DAO
    private final IntegerProperty id;
    private final StringProperty numero;
    private final StringProperty type;
    private final DoubleProperty prix;
    private final StringProperty etat;

    public Room(int id, String numero, String type, double prix, String etat) {
        this.id = new SimpleIntegerProperty(id);
        this.numero = new SimpleStringProperty(numero);
        this.type = new SimpleStringProperty(type);
        this.prix = new SimpleDoubleProperty(prix);
        this.etat = new SimpleStringProperty(etat);
    }

    // --- Getters classiques (Nécessaires pour le DAO) ---
    public int getId() { return id.get(); }
    public String getNumero() { return numero.get(); }
    public String getType() { return type.get(); }
    public double getPrix() { return prix.get(); }
    public String getEtat() { return etat.get(); }

    // --- Setters (Optionnels mais utiles) ---
    public void setNumero(String numero) { this.numero.set(numero); }
    public void setType(String type) { this.type.set(type); }
    public void setPrix(double prix) { this.prix.set(prix); }
    public void setEtat(String etat) { this.etat.set(etat); }

    // --- Propriétés JavaFX (Nécessaires pour le TableView) ---
    public IntegerProperty idProperty() { return id; }
    public StringProperty numeroProperty() { return numero; }
    public StringProperty typeProperty() { return type; }
    public DoubleProperty prixProperty() { return prix; }
    public StringProperty etatProperty() { return etat; }
}