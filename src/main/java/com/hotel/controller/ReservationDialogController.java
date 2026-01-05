package com.hotel.controller;

import com.hotel.dao.ClientDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Client;
import com.hotel.model.Reservation;
import com.hotel.model.Room;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class ReservationDialogController {

    @FXML private ComboBox<Client> clientCombo;
    @FXML private ComboBox<Room> roomCombo;
    @FXML private DatePicker dateArriveePicker;
    @FXML private DatePicker dateDepartPicker;
    @FXML private ComboBox<String> statutCombo;

    private Stage dialogStage;
    private Reservation reservation;
    private boolean okClicked = false;

    @FXML
    public void initialize() {
        // 1. Configurer la liste des statuts
        statutCombo.getItems().addAll("En attente", "Confirmée", "Annulée", "Terminée");
        statutCombo.setValue("En attente");

        // 2. Charger les Clients
        ClientDAO clientDAO = new ClientDAO();
        clientCombo.setItems(clientDAO.getAllClients());

        // Afficher "Nom (Email)" au lieu de l'objet Client brut
        clientCombo.setConverter(new StringConverter<Client>() {
            @Override
            public String toString(Client client) {
                if (client == null) return null;
                return client.getNomComplet() + " (" + client.getEmail() + ")";
            }

            @Override
            public Client fromString(String string) {
                return null; // Pas besoin de conversion inverse ici
            }
        });

        // 3. Charger les Chambres
        RoomDAO roomDAO = new RoomDAO();
        roomCombo.setItems(roomDAO.getAllRooms());

        // Afficher "Chambre 101 - Simple (50€)"
        roomCombo.setConverter(new StringConverter<Room>() {
            @Override
            public String toString(Room room) {
                if (room == null) return null;
                return "Chambre " + room.getNumero() + " - " + room.getType() + " (" + room.getPrix() + "€)";
            }

            @Override
            public Room fromString(String string) {
                return null;
            }
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    // Pré-remplir les champs si on modifie une réservation existante
    public void setReservation(Reservation res) {
        this.reservation = res;
        if (res != null) {
            statutCombo.setValue(res.getStatut());
            dateArriveePicker.setValue(res.getDateArrivee());
            dateDepartPicker.setValue(res.getDateDepart());

            // Sélectionner le bon client dans la liste
            // On parcourt la liste pour trouver l'objet qui a le même ID
            for (Client c : clientCombo.getItems()) {
                if (c.getId() == res.getClientId()) {
                    clientCombo.setValue(c);
                    break;
                }
            }

            // Sélectionner la bonne chambre
            for (Room r : roomCombo.getItems()) {
                if (r.getId() == res.getRoomId()) {
                    roomCombo.setValue(r);
                    break;
                }
            }
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    // Récupérer l'objet Reservation créé/modifié
    public Reservation getReservation() {
        int id = (reservation != null) ? reservation.getId() : 0;
        Client selectedClient = clientCombo.getValue();
        Room selectedRoom = roomCombo.getValue();

        return new Reservation(
                id,
                selectedClient.getId(),
                selectedRoom.getId(),
                dateArriveePicker.getValue(),
                dateDepartPicker.getValue(),
                statutCombo.getValue(),
                selectedClient.getNomComplet(), // Juste pour l'affichage immédiat dans le tableau
                selectedRoom.getNumero()        // Juste pour l'affichage immédiat
        );
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (clientCombo.getValue() == null) errorMessage += "Client invalide !\n";
        if (roomCombo.getValue() == null) errorMessage += "Chambre invalide !\n";
        if (dateArriveePicker.getValue() == null) errorMessage += "Date arrivée invalide !\n";
        if (dateDepartPicker.getValue() == null) errorMessage += "Date départ invalide !\n";

        if (dateArriveePicker.getValue() != null && dateDepartPicker.getValue() != null) {
            if (dateDepartPicker.getValue().isBefore(dateArriveePicker.getValue())) {
                errorMessage += "La date de départ doit être après l'arrivée !\n";
            }
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Champs Invalides");
            alert.setHeaderText("Veuillez corriger les erreurs");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}