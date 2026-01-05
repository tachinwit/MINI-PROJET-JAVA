package com.hotel.util;

import com.hotel.model.User;

public class UserSession {

    private static UserSession instance;
    private User user;

    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public void cleanUserSession() {
        user = null;
    }

    // --- MÉTHODES AJOUTÉES POUR RÉGLER L'ERREUR ---

    // Permet d'appeler UserSession.getInstance().getRole() directement
    public String getRole() {
        if (user != null) {
            return user.getRole();
        }
        return "Admin"; // Valeur par défaut si aucun utilisateur n'est connecté (pour les tests)
    }

    // Permet d'appeler UserSession.getInstance().getUsername() directement
    public String getUsername() {
        if (user != null) {
            return user.getUsername();
        }
        return "admin"; // Valeur par défaut
    }
}