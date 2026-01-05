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

            // 1. CRÉATION DES TABLES
            // Décommentez la ligne ci-dessous pour TOUT EFFACER et recommencer propre (Recommandé pour tester)
            // executeSql(conn, "DROP TABLE IF EXISTS payments, reservations, clients, rooms, users, hotel_config CASCADE");

            createConfigTable(conn);
            createUsersTable(conn);
            createRoomsTable(conn);
            createClientsTable(conn);
            createReservationsTable(conn);
            createPaymentsTable(conn);

            // 2. INSERTION DES DONNÉES (Seulement si les tables sont vides)

            if (isTableEmpty(conn, "hotel_config")) seedConfig(conn);

            if (!userExists(conn, "admin@hotel.com")) {
                createAdmin(conn);
                createReceptionist(conn);
            }

            if (isTableEmpty(conn, "rooms")) seedRooms(conn);
            if (isTableEmpty(conn, "clients")) seedClients(conn);
            if (isTableEmpty(conn, "reservations")) seedReservations(conn);
            if (isTableEmpty(conn, "payments")) seedPayments(conn);

            System.out.println("🌱 Base de données (Version XXL) initialisée avec succès !");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // SEEDERS (DONNÉES)
    // ==========================================

    private static void seedConfig(Connection conn) throws SQLException {
        String sql = "INSERT INTO hotel_config (nom_hotel, taux_taxe) VALUES ('Grand Hôtel Agadir Palace', 20.0)";
        executeSql(conn, sql);
    }

    private static void createAdmin(Connection conn) throws SQLException {
        String sql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin"); ps.setString(2, "admin@hotel.com"); ps.setString(3, "admin123"); ps.setString(4, "Admin");
            ps.executeUpdate();
        }
    }

    private static void createReceptionist(Connection conn) throws SQLException {
        String sql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "reception"); ps.setString(2, "reception@hotel.com"); ps.setString(3, "1234"); ps.setString(4, "Receptionniste");
            ps.executeUpdate();
        }
    }

    private static void seedRooms(Connection conn) throws SQLException {
        String sql = "INSERT INTO rooms (numero, type, prix, etat) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // RDC (Standard)
            addRoomBatch(ps, "101", "Simple", 60.00, "Disponible");
            addRoomBatch(ps, "102", "Double", 80.00, "Occupée");
            addRoomBatch(ps, "103", "Double", 80.00, "Nettoyage");
            addRoomBatch(ps, "104", "Simple", 60.00, "Disponible");
            addRoomBatch(ps, "105", "Triple", 110.00, "Maintenance");
            addRoomBatch(ps, "106", "Simple", 60.00, "Occupée");

            // 1er Étage (Confort)
            addRoomBatch(ps, "201", "Suite", 150.00, "Disponible");
            addRoomBatch(ps, "202", "Double Sup", 100.00, "Occupée");
            addRoomBatch(ps, "203", "Double Sup", 100.00, "Disponible");
            addRoomBatch(ps, "204", "Suite Junior", 130.00, "Occupée");
            addRoomBatch(ps, "205", "Suite", 150.00, "Disponible");

            // 2ème Étage (Luxe)
            addRoomBatch(ps, "301", "Penthouse", 500.00, "Disponible");
            addRoomBatch(ps, "302", "Suite Royale", 400.00, "Nettoyage");
            addRoomBatch(ps, "303", "Luxe", 300.00, "Disponible");

            ps.executeBatch();
            System.out.println("✅ 14 Chambres insérées.");
        }
    }

    private static void seedClients(Connection conn) throws SQLException {
        String sql = "INSERT INTO clients (nom_complet, email, telephone, historique) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Habitués
            addClientBatch(ps, "Jean Dupont", "jean.d@gmail.com", "0611111111", "Client fidèle.");
            addClientBatch(ps, "Marie Curie", "marie.c@science.org", "0622222222", "VIP. Calme requis.");
            addClientBatch(ps, "Elon Musk", "elon@tesla.com", "+15550001", "Paiement Bitcoin.");
            addClientBatch(ps, "Sophie Martin", "s.martin@biz.com", "0633333333", "Voyage pro.");

            // Anciens / Historiques
            addClientBatch(ps, "Alain Delon", "alain@cinema.fr", "0600000001", "Exigeant.");
            addClientBatch(ps, "Victor Hugo", "v.hugo@plume.fr", "0600000002", "Aime écrire la nuit.");
            addClientBatch(ps, "Gustave Eiffel", "tour@paris.fr", "0600000003", "Chambre haute uniquement.");
            addClientBatch(ps, "Coco Chanel", "mode@paris.fr", "0600000004", "Suite uniquement.");

            // Personnages
            addClientBatch(ps, "Tony Stark", "ironman@avengers.com", "+15559999", "VIP.");
            addClientBatch(ps, "Bruce Wayne", "batman@gotham.city", "0699999999", "Discret.");
            addClientBatch(ps, "Harry Potter", "harry@poudlard.uk", "0677777777", "Pas de balai dans la chambre.");
            addClientBatch(ps, "Clark Kent", "super@daily.com", "0655555555", "Lève tôt.");
            addClientBatch(ps, "Diana Prince", "ww@amazon.com", "0644444444", "Guerrière.");

            ps.executeBatch();
            System.out.println("✅ 13 Clients insérés.");
        }
    }

    private static void seedReservations(Connection conn) throws SQLException {
        String sql = "INSERT INTO reservations (client_id, room_id, date_arrivee, date_depart, statut) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            LocalDate today = LocalDate.now();

            // --- ARCHIVES (Terminées) ---
            addResBatch(ps, 1, 1, today.minusDays(365), today.minusDays(360), "Terminée"); // Jean Dupont (An dernier)
            addResBatch(ps, 2, 7, today.minusDays(180), today.minusDays(175), "Terminée"); // Marie Curie (6 mois)
            addResBatch(ps, 5, 2, today.minusDays(90), today.minusDays(88), "Terminée");  // Alain Delon (3 mois)
            addResBatch(ps, 6, 2, today.minusDays(60), today.minusDays(55), "Terminée");  // Victor Hugo (2 mois)

            // --- ANNULATIONS ---
            addResBatch(ps, 7, 12, today.minusDays(30), today.minusDays(25), "Annulée"); // Gustave Eiffel
            addResBatch(ps, 8, 13, today.plusDays(10), today.plusDays(15), "Annulée");   // Coco Chanel
            addResBatch(ps, 3, 14, today.minusDays(1), today.plusDays(2), "Annulée");    // Elon Musk

            // --- RÉCENTS (Terminées ce mois-ci) ---
            addResBatch(ps, 9, 14, today.minusDays(10), today.minusDays(5), "Terminée"); // Tony Stark
            addResBatch(ps, 4, 4, today.minusDays(5), today.minusDays(1), "Terminée");   // Sophie Martin

            // --- EN COURS ---
            addResBatch(ps, 10, 12, today.minusDays(1), today.plusDays(3), "Confirmée"); // Bruce Wayne
            addResBatch(ps, 1, 1, today, today.plusDays(5), "Confirmée");                // Jean Dupont (De retour)
            addResBatch(ps, 12, 7, today.minusDays(1), today.plusDays(2), "Confirmée");  // Clark Kent

            // --- FUTUR ---
            addResBatch(ps, 11, 2, today.plusDays(7), today.plusDays(14), "En attente"); // Harry Potter
            addResBatch(ps, 2, 7, today.plusDays(30), today.plusDays(35), "Confirmée");  // Marie Curie

            ps.executeBatch();
            System.out.println("✅ 14 Réservations insérées.");
        }
    }

    private static void seedPayments(Connection conn) throws SQLException {
        String sql = "INSERT INTO payments (reservation_id, montant, methode, date_paiement) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            LocalDate today = LocalDate.now();

            // Paiements Archives
            addPayBatch(ps, 1, 300.00, "Carte Bancaire", today.minusDays(360));
            addPayBatch(ps, 2, 750.00, "Virement", today.minusDays(175));
            addPayBatch(ps, 3, 1000.00, "Espèces", today.minusDays(88));
            addPayBatch(ps, 4, 400.00, "Chèque", today.minusDays(55));

            // Paiements Récents
            addPayBatch(ps, 8, 2500.00, "Amex", today.minusDays(5)); // Tony Stark
            addPayBatch(ps, 9, 240.00, "Carte Bancaire", today.minusDays(1)); // Sophie

            // Acomptes En Cours
            addPayBatch(ps, 10, 1500.00, "Carte Bancaire", today.minusDays(1)); // Bruce Wayne
            addPayBatch(ps, 11, 100.00, "Espèces", today); // Jean Dupont

            // Acompte Futur
            addPayBatch(ps, 14, 500.00, "Virement", today); // Marie Curie (Acompte)

            ps.executeBatch();
            System.out.println("✅ 9 Paiements insérés.");
        }
    }

    // ==========================================
    // UTILITAIRES & TABLES
    // ==========================================

    private static void createConfigTable(Connection conn) throws SQLException {
        executeSql(conn, "CREATE TABLE IF NOT EXISTS hotel_config (id SERIAL PRIMARY KEY, nom_hotel VARCHAR(100) DEFAULT 'Mon Hôtel', taux_taxe DOUBLE PRECISION DEFAULT 20.0)");
    }
    private static void createUsersTable(Connection conn) throws SQLException {
        executeSql(conn, "CREATE TABLE IF NOT EXISTS users (id SERIAL PRIMARY KEY, username VARCHAR(100) UNIQUE, email VARCHAR(100) UNIQUE NOT NULL, password VARCHAR(255) NOT NULL, role VARCHAR(20) DEFAULT 'Admin')");
    }
    private static void createRoomsTable(Connection conn) throws SQLException {
        executeSql(conn, "CREATE TABLE IF NOT EXISTS rooms (id SERIAL PRIMARY KEY, numero VARCHAR(10) UNIQUE NOT NULL, type VARCHAR(50), prix DECIMAL(10, 2), etat VARCHAR(20))");
    }
    private static void createClientsTable(Connection conn) throws SQLException {
        executeSql(conn, "CREATE TABLE IF NOT EXISTS clients (id SERIAL PRIMARY KEY, nom_complet VARCHAR(100) NOT NULL, email VARCHAR(100), telephone VARCHAR(20), historique TEXT)");
    }
    private static void createReservationsTable(Connection conn) throws SQLException {
        executeSql(conn, "CREATE TABLE IF NOT EXISTS reservations (id SERIAL PRIMARY KEY, client_id INT REFERENCES clients(id) ON DELETE CASCADE, room_id INT REFERENCES rooms(id) ON DELETE SET NULL, date_arrivee DATE, date_depart DATE, statut VARCHAR(20))");
    }
    private static void createPaymentsTable(Connection conn) throws SQLException {
        executeSql(conn, "CREATE TABLE IF NOT EXISTS payments (id SERIAL PRIMARY KEY, reservation_id INT REFERENCES reservations(id) ON DELETE CASCADE, montant DECIMAL(10, 2), methode VARCHAR(50), date_paiement DATE DEFAULT CURRENT_DATE)");
    }

    private static void executeSql(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement()) { stmt.execute(sql); }
    }
    private static boolean isTableEmpty(Connection conn, String tableName) throws SQLException {
        DatabaseMetaData dbm = conn.getMetaData();
        ResultSet tables = dbm.getTables(null, null, tableName, null);
        if (!tables.next()) return true;
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1) == 0;
        }
        return false;
    }
    private static boolean userExists(Connection conn, String identifier) throws SQLException {
        DatabaseMetaData dbm = conn.getMetaData();
        ResultSet tables = dbm.getTables(null, null, "users", null);
        if (!tables.next()) return false;
        String sql = "SELECT COUNT(*) FROM users WHERE email = ? OR username = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, identifier); pstmt.setString(2, identifier);
            try (ResultSet rs = pstmt.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        }
        return false;
    }
    private static void addRoomBatch(PreparedStatement ps, String num, String type, double prix, String etat) throws SQLException {
        ps.setString(1, num); ps.setString(2, type); ps.setDouble(3, prix); ps.setString(4, etat); ps.addBatch();
    }
    private static void addClientBatch(PreparedStatement ps, String nom, String mail, String tel, String hist) throws SQLException {
        ps.setString(1, nom); ps.setString(2, mail); ps.setString(3, tel); ps.setString(4, hist); ps.addBatch();
    }
    private static void addResBatch(PreparedStatement ps, int cId, int rId, LocalDate arr, LocalDate dep, String stat) throws SQLException {
        ps.setInt(1, cId); ps.setInt(2, rId); ps.setDate(3, Date.valueOf(arr)); ps.setDate(4, Date.valueOf(dep)); ps.setString(5, stat); ps.addBatch();
    }
    private static void addPayBatch(PreparedStatement ps, int rId, double mt, String meth, LocalDate date) throws SQLException {
        ps.setInt(1, rId); ps.setDouble(2, mt); ps.setString(3, meth); ps.setDate(4, Date.valueOf(date)); ps.addBatch();
    }
}