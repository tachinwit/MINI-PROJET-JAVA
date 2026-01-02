package com.hotel.util;

import java.sql.*;
import java.time.LocalDate;

public class DatabaseSeeder {

    public static void seed() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                System.out.println("⚠️ Pas de connexion, seed annulé.");
                return;
            }

            // 1. CRÉATION DES TABLES (Dans l'ordre pour les Foreign Keys)
            createUsersTable(conn);
            createRoomsTable(conn);
            createClientsTable(conn);
            createReservationsTable(conn);
            createPaymentsTable(conn);

            // 2. INSERTION DES DONNÉES (Seulement si vide)

            // --- USERS ---
            if (!userExists(conn, "admin@hotel.com")) {
                createAdmin(conn);
            }

            // --- ROOMS ---
            if (isTableEmpty(conn, "rooms")) {
                seedRooms(conn);
            }

            // --- CLIENTS ---
            if (isTableEmpty(conn, "clients")) {
                seedClients(conn);
            }

            // --- RESERVATIONS (Dépend de Rooms et Clients) ---
            if (isTableEmpty(conn, "reservations")) {
                seedReservations(conn);
            }

            // --- PAIEMENTS (Dépend de Reservations) ---
            if (isTableEmpty(conn, "payments")) {
                seedPayments(conn);
            }

            System.out.println("🌱 Base de données initialisée avec succès !");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // MÉTHODES DE CRÉATION DE TABLES (SQL)
    // ==========================================

    private static void createUsersTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                "id SERIAL PRIMARY KEY, " +
                "email VARCHAR(100) UNIQUE NOT NULL, " + // Changé en 'username' dans votre code UserDAO, adaptez si besoin
                "username VARCHAR(100) UNIQUE, " +       // Ajout sécurité pour compatibilité
                "password VARCHAR(255) NOT NULL, " +
                "role VARCHAR(20) DEFAULT 'Admin'" +
                ")";
        executeSql(conn, sql);
    }

    private static void createRoomsTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS rooms (" +
                "id SERIAL PRIMARY KEY, " +
                "numero VARCHAR(10) UNIQUE NOT NULL, " +
                "type VARCHAR(50), " +
                "prix DECIMAL(10, 2), " +
                "etat VARCHAR(20)" +
                ")";
        executeSql(conn, sql);
    }

    private static void createClientsTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS clients (" +
                "id SERIAL PRIMARY KEY, " +
                "nom_complet VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100), " +
                "telephone VARCHAR(20), " +
                "historique TEXT" +
                ")";
        executeSql(conn, sql);
    }

    private static void createReservationsTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS reservations (" +
                "id SERIAL PRIMARY KEY, " +
                "client_id INT REFERENCES clients(id) ON DELETE CASCADE, " +
                "room_id INT REFERENCES rooms(id) ON DELETE SET NULL, " +
                "date_arrivee DATE, " +
                "date_depart DATE, " +
                "statut VARCHAR(20)" +
                ")";
        executeSql(conn, sql);
    }

    private static void createPaymentsTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS payments (" +
                "id SERIAL PRIMARY KEY, " +
                "reservation_id INT REFERENCES reservations(id) ON DELETE CASCADE, " +
                "montant DECIMAL(10, 2), " +
                "methode VARCHAR(50), " +
                "date_paiement DATE DEFAULT CURRENT_DATE" +
                ")";
        executeSql(conn, sql);
    }

    // ==========================================
    // MÉTHODES D'INSERTION DE DONNÉES (SEED)
    // ==========================================

    private static void createAdmin(Connection conn) throws SQLException {
        // On insère à la fois email et username pour être sûr que ça marche avec votre UserDAO actuel
        String sql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "admin");
            pstmt.setString(2, "admin@hotel.com");
            pstmt.setString(3, "admin123");
            pstmt.setString(4, "Admin");
            pstmt.executeUpdate();
            System.out.println("✅ Admin créé.");
        }
    }

    private static void seedRooms(Connection conn) throws SQLException {
        String sql = "INSERT INTO rooms (numero, type, prix, etat) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Chambre 101
            addRoomBatch(pstmt, "101", "Simple", 60.00, "Disponible");
            // Chambre 102
            addRoomBatch(pstmt, "102", "Double", 90.00, "Occupée");
            // Chambre 201
            addRoomBatch(pstmt, "201", "Suite", 150.00, "Nettoyage");
            // Chambre 202
            addRoomBatch(pstmt, "202", "Double", 95.00, "Disponible");

            pstmt.executeBatch();
            System.out.println("✅ Chambres insérées.");
        }
    }

    private static void seedClients(Connection conn) throws SQLException {
        String sql = "INSERT INTO clients (nom_complet, email, telephone, historique) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            addClientBatch(pstmt, "Jean Dupont", "jean@mail.com", "0601020304", "Client fidèle");
            addClientBatch(pstmt, "Marie Curie", "marie@science.fr", "0699887766", "VIP");
            addClientBatch(pstmt, "Paul Martin", "paul@test.com", "0755443322", "Nouveau");

            pstmt.executeBatch();
            System.out.println("✅ Clients insérés.");
        }
    }

    private static void seedReservations(Connection conn) throws SQLException {
        // On suppose que les IDs 1, 2, 3 existent car on vient de les créer
        String sql = "INSERT INTO reservations (client_id, room_id, date_arrivee, date_depart, statut) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Réservation passée (pour l'historique)
            addResBatch(pstmt, 1, 1, LocalDate.now().minusDays(10), LocalDate.now().minusDays(5), "Terminée");
            // Réservation en cours
            addResBatch(pstmt, 2, 2, LocalDate.now().minusDays(1), LocalDate.now().plusDays(3), "Confirmée");
            // Réservation future
            addResBatch(pstmt, 3, 4, LocalDate.now().plusDays(10), LocalDate.now().plusDays(15), "En attente");

            pstmt.executeBatch();
            System.out.println("✅ Réservations insérées.");
        }
    }

    private static void seedPayments(Connection conn) throws SQLException {
        String sql = "INSERT INTO payments (reservation_id, montant, methode, date_paiement) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Paiement pour la réservation 1 (Terminée)
            addPayBatch(pstmt, 1, 300.00, "Carte", LocalDate.now().minusDays(5));
            // Acompte pour la réservation 2 (En cours)
            addPayBatch(pstmt, 2, 100.00, "Espèce", LocalDate.now().minusDays(1));

            pstmt.executeBatch();
            System.out.println("✅ Paiements insérés.");
        }
    }

    // ==========================================
    // UTILITAIRES
    // ==========================================

    private static void executeSql(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    private static boolean isTableEmpty(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        }
        return false;
    }

    private static boolean userExists(Connection conn, String identifier) throws SQLException {
        // Vérifie email ou username
        String sql = "SELECT COUNT(*) FROM users WHERE email = ? OR username = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, identifier);
            pstmt.setString(2, identifier);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Helpers pour Batch
    private static void addRoomBatch(PreparedStatement ps, String num, String type, double prix, String etat) throws SQLException {
        ps.setString(1, num);
        ps.setString(2, type);
        ps.setDouble(3, prix);
        ps.setString(4, etat);
        ps.addBatch();
    }
    private static void addClientBatch(PreparedStatement ps, String nom, String mail, String tel, String hist) throws SQLException {
        ps.setString(1, nom);
        ps.setString(2, mail);
        ps.setString(3, tel);
        ps.setString(4, hist);
        ps.addBatch();
    }
    private static void addResBatch(PreparedStatement ps, int cId, int rId, LocalDate arr, LocalDate dep, String stat) throws SQLException {
        ps.setInt(1, cId);
        ps.setInt(2, rId);
        ps.setDate(3, Date.valueOf(arr));
        ps.setDate(4, Date.valueOf(dep));
        ps.setString(5, stat);
        ps.addBatch();
    }
    private static void addPayBatch(PreparedStatement ps, int rId, double mt, String meth, LocalDate date) throws SQLException {
        ps.setInt(1, rId);
        ps.setDouble(2, mt);
        ps.setString(3, meth);
        ps.setDate(4, Date.valueOf(date));
        ps.addBatch();
    }
}