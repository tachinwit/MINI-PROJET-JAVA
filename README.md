🏨 Hotel Luxe Manager - Application de Gestion Hôtelière
Une application de bureau moderne et complète pour la gestion administrative d'un hôtel, développée en Java / JavaFX. Ce projet a été conçu selon l'architecture MVC (Modèle-Vue-Contrôleur) et utilise le pattern DAO pour une interaction robuste avec la base de données.

📸 Aperçu de l'Interface
(Insère ici une capture d'écran de ton Dashboard ou de la page de Login)

L'interface propose un design soigné et intuitif pour faciliter le travail des réceptionnistes et administrateurs.

🚀 Fonctionnalités Principales
L'application couvre l'ensemble du cycle de vie de la gestion hôtelière :

🔐 Authentification & Sécurité
Connexion sécurisée pour les administrateurs et employés.

Inscription de nouveaux utilisateurs.

Gestion de session (UserSession) pour sécuriser l'accès aux modules.

📊 Dashboard (Tableau de Bord)
Indicateurs clés (KPI) en temps réel : Taux d'occupation, Revenus du jour, Réservations actives.

Graphiques dynamiques visualisant l'évolution du chiffre d'affaires.

Liste des réservations récentes générée dynamiquement.

🛏️ Gestion des Chambres
Liste interactive des chambres avec filtrage avancé (par type, statut, numéro).

Mise à jour du statut (Libre, Occupée, Nettoyage) en temps réel.

Ajout et modification des informations des chambres.

📅 Gestion des Réservations
Création, modification et annulation de réservations.

Visualisation claire des dates d'arrivée et de départ.

Attribution automatique ou manuelle des chambres.

👥 Gestion des Clients
Base de données clients complète (Coordonnées, Historique).

Recherche rapide de clients existants.

💳 Facturation & Paiements
Suivi des paiements effectués et restants.

Génération d'états de paiement.

🛠️ Architecture & Technologies
Ce projet démontre une maîtrise des concepts avancés de développement Java :

Langage : Java 17+

Interface Graphique : JavaFX (FXML + CSS personnalisé).

Base de Données : PostgreSQL.

Architecture :

MVC : Séparation claire entre la vue (.fxml), le contrôleur (Controller.java) et le modèle.

DAO (Data Access Object) : Abstraction de la couche de données (ex: UserDAO, RoomDAO) pour sécuriser et centraliser les requêtes SQL.

Singleton : Utilisation pour la gestion de la session utilisateur et la connexion BDD.

Build Tool : Maven.

⚙️ Installation et Configuration
Prérequis :

JDK 17 ou supérieur installé.

Maven installé.

PostgreSQL installé et configuré.

Cloner le dépôt :

Bash
**
git clone https://github.com/tachinwit/MINI-PROJET-JAVA.git
cd Gestion-Hotel
**

Configuration de la Base de Données :

Créez une base de données nommée gestion_hotel_db dans PostgreSQL.

Configurez vos identifiants dans le fichier src/main/java/com/hotel/util/DatabaseConnection.java.

(Optionnel) Utilisez la classe DatabaseSeeder pour initialiser les tables et données de test.

Lancer l'application :

Bash
**
mvn clean javafx:run
**

👤 Auteurs
Islam Oulhassane - Backend & Architecture

 Ilyas Sroubi- Frontend & Design FXML

Projet réalisé dans le cadre du module "Programmation Objet Avancée".
