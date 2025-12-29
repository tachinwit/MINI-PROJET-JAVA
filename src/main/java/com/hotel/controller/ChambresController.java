package com.hotel.controller;

import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;

public class ChambresController {

    @FXML private TableView<Room> roomsTable;
    @FXML private TableColumn<Room, String> numeroColumn;
    @FXML private TableColumn<Room, String> typeColumn;
    @FXML private TableColumn<Room, Double> prixColumn;
    @FXML private TableColumn<Room, String> statutColumn;
    @FXML private TableColumn<Room, Void> actionsColumn; // Colonne pour les boutons

    @FXML private TextField rechercheField;
    @FXML private ChoiceBox<String> filtreChoiceBox;

    private ObservableList<Room> roomList;
    private RoomDAO roomDAO;

    @FXML
    public void initialize() {
        roomDAO = new RoomDAO();

        // Configuration des colonnes de données
        numeroColumn.setCellValueFactory(new PropertyValueFactory<>("numero"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        prixColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("etat"));

        // --- Configuration de la colonne ACTIONS (Boutons) ---
        actionsColumn.setCellFactory(new Callback<>() {
            @Override
            public TableCell<Room, Void> call(TableColumn<Room, Void> param) {
                return new TableCell<>() {
                    private final Button editBtn = new Button("Modifier");
                    private final Button deleteBtn = new Button("Supprimer");
                    private final HBox pane = new HBox(10, editBtn, deleteBtn);

                    {
                        // Styles CSS (optionnel pour faire joli)
                        editBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-size: 11px;");
                        deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 11px;");

                        // Clic sur Modifier
                        editBtn.setOnAction(event -> {
                            Room room = getTableView().getItems().get(getIndex());
                            handleModifierChambre(room);
                        });

                        // Clic sur Supprimer
                        deleteBtn.setOnAction(event -> {
                            Room room = getTableView().getItems().get(getIndex());
                            handleSupprimerChambre(room);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(pane);
                        }
                    }
                };
            }
        });

        refreshTable();
        setupSearchFilter();
    }

    // --- Méthode pour rafraîchir le tableau ---
    private void refreshTable() {
        roomList = roomDAO.getAllRooms();
        roomsTable.setItems(roomList);
        setupSearchFilter(); // Réappliquer le filtre après rechargement
    }

    // --- Gestion de la recherche ---
    private void setupSearchFilter() {
        FilteredList<Room> filteredData = new FilteredList<>(roomList, b -> true);
        rechercheField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(room -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();
                return room.getNumero().toLowerCase().contains(lowerCaseFilter) ||
                        room.getType().toLowerCase().contains(lowerCaseFilter);
            });
        });
        roomsTable.setItems(filteredData);
    }

    // --- Action : Ajouter une chambre ---
    @FXML
    private void handleAjouterChambre() {
        showRoomDialog(null);
    }

    // --- Action : Modifier une chambre ---
    private void handleModifierChambre(Room room) {
        showRoomDialog(room);
    }

    // --- Méthode générique pour ouvrir le dialogue (Ajout ou Modif) ---
    private void showRoomDialog(Room roomToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotel/view/room_dialog.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(roomToEdit == null ? "Ajouter Chambre" : "Modifier Chambre");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(roomsTable.getScene().getWindow());
            dialogStage.setScene(new Scene(page));

            RoomDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setRoom(roomToEdit); // Pré-remplit si modification

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                if (roomToEdit == null) {
                    roomDAO.addRoom(controller.getRoom());
                } else {
                    // Pour la modification, on récupère les nouvelles infos mais on garde l'ID original
                    Room updatedRoom = controller.getRoom();
                    // Note: Assurez-vous que RoomDialogController met à jour l'objet existant ou que l'on gère l'ID
                    // Ici, RoomDialogController crée un "new Room()", donc il faut transférer l'ID si c'est une update
                    // Mais le plus simple est de modifier RoomDialogController pour qu'il modifie l'objet existant.
                    // Pour l'instant, supposons que getRoom renvoie un objet avec les nouvelles valeurs.
                    // Important: Il faut récupérer l'ID de la chambre qu'on modifie !
                    Room newValues = controller.getRoom();
                    // On recrée un objet Room avec l'ID d'origine pour que l'update SQL fonctionne
                    Room roomWithId = new Room(
                            roomToEdit.getId(),
                            newValues.getNumero(),
                            newValues.getType(),
                            newValues.getPrix(),
                            newValues.getEtat()
                    );
                    roomDAO.updateRoom(roomWithId);
                }
                refreshTable();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Action : Supprimer une chambre ---
    private void handleSupprimerChambre(Room room) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la chambre " + room.getNumero() + " ?");
        alert.setContentText("Cette action est irréversible.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            roomDAO.deleteRoom(room.getId());
            refreshTable();
        }
    }
}