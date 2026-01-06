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
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import java.io.IOException;

public class ChambresController {

    @FXML private TableView<Room> roomsTable;
    @FXML private TableColumn<Room, Integer> idColumn;
    @FXML private TableColumn<Room, String> numeroColumn;
    @FXML private TableColumn<Room, String> typeColumn;
    @FXML private TableColumn<Room, Double> prixColumn;
    @FXML private TableColumn<Room, String> statutColumn;
    @FXML private TableColumn<Room, Void> actionsColumn;

    @FXML private TextField rechercheField;
    @FXML private ChoiceBox<String> filtreChoiceBox;

    private ObservableList<Room> roomList;
    private RoomDAO roomDAO;

    @FXML
    public void initialize() {
        roomDAO = new RoomDAO();

        // 1. Configuration des colonnes
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        numeroColumn.setCellValueFactory(new PropertyValueFactory<>("numero"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        prixColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("etat"));
        statutColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("status-success", "status-warning", "status-danger", "status-badge");
                setGraphic(null);
                setText(null);

                if (!empty && item != null) {
                    Label badge = new Label(item);
                    badge.getStyleClass().add("status-badge");

                    if (item.equalsIgnoreCase("Disponible")) {
                        badge.getStyleClass().add("status-success");
                    } else if (item.equalsIgnoreCase("Occupée")) {
                        badge.getStyleClass().add("status-warning");
                    } else {
                        badge.getStyleClass().add("status-danger");
                    }
                    setGraphic(badge);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        // 3. Colonne Actions (Style identique à ClientsController)
        setupActionsColumn();

        // 4. Initialisation Filtres & Recherche
        if (filtreChoiceBox != null) {
            filtreChoiceBox.getSelectionModel().selectFirst();
            filtreChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }
        if (rechercheField != null) {
            rechercheField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }

        refreshTable();
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            // Création des boutons
            private final Button editBtn = new Button("Modifier");
            private final Button deleteBtn = new Button("Supprimer");

            // HBox avec espacement de 10px pour "étaler" les boutons comme sur ta capture
            private final HBox pane = new HBox(10, editBtn, deleteBtn);

            {
                pane.setAlignment(Pos.CENTER); // Centrer les boutons dans la colonne

                // --- STYLE EXACT DE CLIENTS CONTROLLER ---
                editBtn.setStyle("-fx-background-color: #d9c993; -fx-text-fill: white; -fx-font-size: 11px; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 11px; -fx-cursor: hand;");

                // Actions
                editBtn.setOnAction(event -> {
                    Room room = getTableView().getItems().get(getIndex());
                    handleModifierChambre(room);
                });

                deleteBtn.setOnAction(event -> {
                    Room room = getTableView().getItems().get(getIndex());
                    handleSupprimerChambre(room);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    private void refreshTable() {
        roomList = roomDAO.getAllRooms();
        applyFilters();
    }

    private void applyFilters() {
        if (roomList == null) return;
        FilteredList<Room> filteredData = new FilteredList<>(roomList, b -> true);

        filteredData.setPredicate(room -> {
            String searchText = (rechercheField != null && rechercheField.getText() != null)
                    ? rechercheField.getText().toLowerCase() : "";

            boolean matchText = room.getNumero().toLowerCase().contains(searchText) ||
                    room.getType().toLowerCase().contains(searchText);

            String statusFilter = (filtreChoiceBox != null) ? filtreChoiceBox.getValue() : "Tout";
            boolean matchStatus = true;
            if (statusFilter != null && !statusFilter.equals("Tout") && !statusFilter.equals("Filtrer")) {
                matchStatus = room.getEtat().equalsIgnoreCase(statusFilter);
            }
            return matchText && matchStatus;
        });
        roomsTable.setItems(filteredData);
    }

    @FXML private void handleAjouterChambre() { showRoomDialog(null); }
    private void handleModifierChambre(Room room) { showRoomDialog(room); }

    private void showRoomDialog(Room roomToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotel/view/room_dialog.fxml"));
            Region page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(roomToEdit == null ? "Ajouter Chambre" : "Modifier Chambre");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(roomsTable.getScene().getWindow());
            dialogStage.setScene(new Scene(page));

            RoomDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setRoom(roomToEdit);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                Room result = controller.getRoom();
                if (roomToEdit == null) {
                    roomDAO.addRoom(result);
                } else {
                    Room update = new Room(roomToEdit.getId(), result.getNumero(), result.getType(), result.getPrix(), result.getEtat());
                    roomDAO.updateRoom(update);
                }
                refreshTable();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleSupprimerChambre(Room room) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer la chambre " + room.getNumero() + " ?", ButtonType.YES, ButtonType.NO);
        if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            roomDAO.deleteRoom(room.getId());
            refreshTable();
        }
    }
}