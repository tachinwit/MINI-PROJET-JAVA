package com.hotel;

import com.hotel.util.DatabaseConnection;
import java.sql.Connection;

public class TestConnexion {
    public static void main(String[] args) {
        System.out.println("--- TEST DE CONNEXION ---");

        Connection conn = DatabaseConnection.getConnection();

        if (conn != null) {
            System.out.println("✅ SUCCÈS : La connexion fonctionne !");
        } else {
            System.out.println("❌ ÉCHEC : La connexion est null.");
            System.out.println("Regardez l'erreur rouge juste au-dessus pour la cause exacte.");
        }
    }
}