package com.hotel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // CORRECTION ICI : on vise la base "gestion_hotel_db"
    private static final String URL = "jdbc:postgresql://localhost:5432/gestion_hotel_db";

    // Vérifiez que ces identifiants sont bien ceux de votre pgAdmin
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Cette ligne force le chargement du driver (aide à résoudre votre erreur)
            Class.forName("org.postgresql.Driver");

            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connexion réussie !");

        } catch (ClassNotFoundException e) {
            System.err.println("❌ CRITIQUE : Le Driver est MANQUANT ! Avez-vous rechargé le pom.xml ?");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL : Vérifiez si pgAdmin est ouvert et le mot de passe correct.");
            e.printStackTrace();
        }
        return conn;
    }
}