package com.hotel.controller;

import com.hotel.dao.ConfigDAO;
import com.hotel.dao.UserDAO;
import com.hotel.model.User;
import com.hotel.util.UserSession;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class ParametresController {

    @FXML private VBox configSection;
    @FXML private VBox employeesSection;
    @FXML private Button addUserBtn; // Bouton défini dans votre FXML

    @FXML private PasswordField nouveauMotDePasseField;
    @FXML private TableView<User> employesTable;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private TableColumn<User, Void> actionsColumn;

    @FXML private TextField taxesField;
    @FXML private TextField nomHotelField;

    private final UserDAO userDAO = new UserDAO();
    private final ConfigDAO configDAO = new ConfigDAO();

    @FXML
    public void initialize() {
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        // Configuration de la colonne Actions (Modifier + Supprimer)
        setupActionsColumn();

        // Gestion des droits (Admin vs Réceptionniste)
        checkPermissions();

        // Chargement des données
        loadConfig();
        loadEmployes();
    }

    private void checkPermissions() {
        String currentRole = "Guest";

        // Récupération du rôle via la Session
        if (UserSession.getInstance() != null && UserSession.getInstance().getUser() != null) {
            currentRole = UserSession.getInstance().getRole();
        }

        // Si l'utilisateur N'EST PAS Admin
        if (!"Admin".equalsIgnoreCase(currentRole)) {

            // 1. On cache la section Configuration (comme avant)
            if (configSection != null) {
                configSection.setVisible(false);
                configSection.setManaged(false);
            }

            // 2. AJOUT : On cache le bouton "Nouvel Employé"
            if (addUserBtn != null) {
                addUserBtn.setVisible(false);
                addUserBtn.setManaged(false);
            }

            // 3. On cache la colonne "Actions" (Modifier/Supprimer)
            if (actionsColumn != null) {
                actionsColumn.setVisible(false);
            }
        }
    }

    // --- COLONNE ACTIONS (MODIFIER & SUPPRIMER) ---
    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            // Création des boutons
            private final Button editBtn = new Button("✎");
            private final Button deleteBtn = new Button("✘");
            private final HBox pane = new HBox(5, editBtn, deleteBtn); // Espace de 5px entre les boutons

            {
                // Style Bouton MODIFIER (Bleu)
                editBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 10px; -fx-min-width: 25px;");
                editBtn.setTooltip(new Tooltip("Modifier"));
                editBtn.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    handleEditUser(user);
                });

                // Style Bouton SUPPRIMER (Rouge)
                deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 10px; -fx-min-width: 25px;");
                deleteBtn.setTooltip(new Tooltip("Supprimer"));
                deleteBtn.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    handleDeleteUser(user);
                });

                pane.setAlignment(javafx.geometry.Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    // --- GESTION AJOUT / MODIFICATION ---

    // 1. Ajouter
    @FXML
    public void handleAddUser() {
        openUserDialog(null);
    }

    // 2. Modifier
    private void handleEditUser(User user) {
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            // Optionnel : Empêcher de modifier l'admin principal si vous voulez
        }
        openUserDialog(user);
    }

    // Méthode commune pour ouvrir la fenêtre
    private void openUserDialog(User existingUser) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotel/view/user_dialog.fxml"));
            Region page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(existingUser == null ? "Nouvel Employé" : "Modifier Employé");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(employesTable.getScene().getWindow());
            dialogStage.setScene(new Scene(page));

            UserDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            // Si modification, on remplit les champs
            if (existingUser != null) {
                controller.initData(existingUser);
            }

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                UserDialogController.UserDataResult data = controller.getResult();

                if (existingUser == null) {
                    // CAS CRÉATION
                    if (userDAO.addUserComplete(data.user, data.email, data.pass, data.role)) {
                        showAlert(Alert.AlertType.INFORMATION, "Succès", "Utilisateur créé.");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Email ou utilisateur déjà pris.");
                    }
                } else {
                    // CAS MODIFICATION
                    // On met à jour l'objet User temporaire avec les nouvelles données
                    User updatedUser = new User(existingUser.getId(), data.user, data.email, data.role);

                    if (userDAO.updateUser(updatedUser, data.pass)) {
                        showAlert(Alert.AlertType.INFORMATION, "Succès", "Utilisateur modifié.");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de modifier.");
                    }
                }
                loadEmployes(); // Rafraîchir le tableau
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- SUPPRESSION ---
    private void handleDeleteUser(User user) {
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            showAlert(Alert.AlertType.WARNING, "Impossible", "Vous ne pouvez pas supprimer l'administrateur principal.");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Suppression");
        alert.setHeaderText("Supprimer " + user.getUsername() + " ?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            userDAO.deleteUser(user.getId());
            loadEmployes();
        }
    }

    // --- AUTRES (Config, Load...) ---
    private void loadConfig() {
        ConfigDAO.HotelConfig config = configDAO.getConfig();
        if (nomHotelField != null) nomHotelField.setText(config.nom);
        if (taxesField != null) taxesField.setText(String.valueOf(config.taxe));
    }

    private void loadEmployes() {
        employesTable.setItems(userDAO.getAllUsers());
    }

    @FXML
    public void handleUpdatePassword() {
        String newPass = nouveauMotDePasseField.getText();

        // 1. Récupérer l'utilisateur connecté via la Session
        String currentUser = null;
        if (UserSession.getInstance() != null && UserSession.getInstance().getUser() != null) {
            currentUser = UserSession.getInstance().getUsername();
        }

        // 2. Vérifications de sécurité
        if (currentUser == null) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Aucun utilisateur connecté détecté.");
            return;
        }

        if (newPass == null || newPass.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Le mot de passe ne peut pas être vide.");
            return;
        }

        // 3. Tentative de mise à jour
        if (userDAO.updatePassword(currentUser, newPass)) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Le mot de passe de " + currentUser + " a été mis à jour !");
            nouveauMotDePasseField.clear();
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de mettre à jour le mot de passe en base de données.");
        }
    }

    @FXML public void handleSaveConfig() {
        // Code sauvegarde config (comme avant)
        try {
            configDAO.updateConfig(nomHotelField.getText(), Double.parseDouble(taxesField.getText()));
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Config enregistrée.");
        } catch(Exception e) { showAlert(Alert.AlertType.ERROR, "Erreur", "Valeurs invalides."); }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}