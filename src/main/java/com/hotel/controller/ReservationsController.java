package com.hotel.controller;

import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Reservation;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class ReservationsController {

    @FXML private DatePicker dateArriveePicker;
    @FXML private DatePicker dateDepartPicker;
    @FXML private TextField rechercheClientField;
    @FXML private TableView<Reservation> reservationsTable;

    @FXML private TableColumn<Reservation, Integer> idColumn;
    @FXML private TableColumn<Reservation, String> clientColumn;
    @FXML private TableColumn<Reservation, String> chambreColumn;
    @FXML private TableColumn<Reservation, LocalDate> arriveeColumn;
    @FXML private TableColumn<Reservation, LocalDate> departColumn;
    @FXML private TableColumn<Reservation, String> statutColumn;
    @FXML private TableColumn<Reservation, Void> actionsColumn;

    private ReservationDAO reservationDAO;
    private ObservableList<Reservation> reservationList;
    private FilteredList<Reservation> filteredData;

    @FXML
    public void initialize() {
        reservationDAO = new ReservationDAO();

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        chambreColumn.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        arriveeColumn.setCellValueFactory(new PropertyValueFactory<>("dateArrivee"));
        departColumn.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));

        setupActionsColumn();
        loadReservations();
        setupFilters();
    }

    private void loadReservations() {
        reservationList = reservationDAO.getAllReservations();

        filteredData = new FilteredList<>(reservationList, b -> true);
        SortedList<Reservation> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(reservationsTable.comparatorProperty());

        reservationsTable.setItems(sortedData);
    }

    private void setupFilters() {
        rechercheClientField.textProperty().addListener((obs, old, newVal) -> applyFilters());
        dateArriveePicker.valueProperty().addListener((obs, old, newVal) -> applyFilters());
        dateDepartPicker.valueProperty().addListener((obs, old, newVal) -> applyFilters());
    }

    private void applyFilters() {
        filteredData.setPredicate(res -> {
            String filterText = rechercheClientField.getText();
            boolean matchClient = (filterText == null || filterText.isEmpty()) ||
                    (res.getClientName() != null && res.getClientName().toLowerCase().contains(filterText.toLowerCase()));

            boolean matchArrivee = (dateArriveePicker.getValue() == null) ||
                    !res.getDateArrivee().isBefore(dateArriveePicker.getValue());

            boolean matchDepart = (dateDepartPicker.getValue() == null) ||
                    !res.getDateDepart().isAfter(dateDepartPicker.getValue());

            return matchClient && matchArrivee && matchDepart;
        });
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Modifier");
            private final Button deleteBtn = new Button("Supprimer");
            private final HBox pane = new HBox(10, editBtn, deleteBtn);

            {
                // Styles
                editBtn.setStyle("-fx-background-color: #d9c993; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-cursor: hand;");

                // Actions
                editBtn.setOnAction(event -> {
                    Reservation res = getTableView().getItems().get(getIndex());
                    handleModifierReservation(res);
                });

                deleteBtn.setOnAction(event -> {
                    Reservation res = getTableView().getItems().get(getIndex());
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer la réservation ?", ButtonType.YES, ButtonType.NO);
                    if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                        reservationDAO.deleteReservation(res.getId());
                        loadReservations();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    @FXML
    public void handleNouvelleReservation() {
        showReservationDialog(null);
    }

    private void handleModifierReservation(Reservation reservation) {
        showReservationDialog(reservation);
    }

    // Méthode unique pour ouvrir le dialogue (Ajout ou Modif)
    private void showReservationDialog(Reservation resToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotel/view/reservation_dialog.fxml"));
            Region page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(resToEdit == null ? "Nouvelle Réservation" : "Modifier Réservation");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(reservationsTable.getScene().getWindow());
            dialogStage.setScene(new Scene(page));

            ReservationDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setReservation(resToEdit); // Passe la réservation (ou null)

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                Reservation result = controller.getReservation();

                // ID à exclure de la vérif de dispo (0 si ajout, ID réel si modif)
                int excludeId = (resToEdit == null) ? 0 : resToEdit.getId();

                // 1. Vérification disponibilité
                if (reservationDAO.isRoomAvailable(result.getRoomId(), result.getDateArrivee(), result.getDateDepart(), excludeId)) {

                    if (resToEdit == null) {
                        // AJOUT
                        reservationDAO.addReservation(result);
                    } else {
                        // MODIFICATION
                        reservationDAO.updateReservation(result);
                    }

                    // Mise à jour statut chambre SI c'est pour aujourd'hui
                    if (result.getDateArrivee().equals(LocalDate.now())) {
                        RoomDAO roomDAO = new RoomDAO();
                        // Si le statut est "Annulée" ou "Terminée", on libère la chambre
                        if (result.getStatut().equals("Annulée") || result.getStatut().equals("Terminée")) {
                            roomDAO.updateRoomStatus(result.getRoomId(), "Disponible");
                        } else {
                            roomDAO.updateRoomStatus(result.getRoomId(), "Occupée");
                        }
                    }

                    loadReservations(); // Rafraîchir

                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Erreur");
                    alert.setHeaderText("Chambre indisponible");
                    alert.setContentText("Cette chambre est occupée sur cette période.");
                    alert.showAndWait();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}