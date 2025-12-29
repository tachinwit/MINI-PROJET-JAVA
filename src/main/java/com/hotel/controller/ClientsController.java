package com.hotel.controller;

import com.hotel.dao.ClientDAO;
import com.hotel.model.Client;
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

public class ClientsController {

    @FXML private TextField rechercheField;
    @FXML private TableView<Client> clientsTable;

    @FXML private TableColumn<Client, Integer> idColumn;
    @FXML private TableColumn<Client, String> nomCompletColumn;
    @FXML private TableColumn<Client, String> emailColumn;
    @FXML private TableColumn<Client, String> telephoneColumn;
    @FXML private TableColumn<Client, String> historiqueColumn;
    @FXML private TableColumn<Client, Void> actionsColumn; // Colonne boutons

    private ClientDAO clientDAO;
    private ObservableList<Client> clientList;

    @FXML
    public void initialize() {
        clientDAO = new ClientDAO();

        // 1. Lier les données
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomCompletColumn.setCellValueFactory(new PropertyValueFactory<>("nomComplet"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        telephoneColumn.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        historiqueColumn.setCellValueFactory(new PropertyValueFactory<>("historique"));

        // 2. Créer les boutons Modifier / Supprimer
        actionsColumn.setCellFactory(new Callback<>() {
            @Override
            public TableCell<Client, Void> call(TableColumn<Client, Void> param) {
                return new TableCell<>() {
                    private final Button editBtn = new Button("Modifier");
                    private final Button deleteBtn = new Button("Supprimer");
                    private final HBox pane = new HBox(10, editBtn, deleteBtn);

                    {
                        editBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-size: 11px;");
                        deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 11px;");

                        editBtn.setOnAction(event -> handleModifierClient(getTableView().getItems().get(getIndex())));
                        deleteBtn.setOnAction(event -> handleSupprimerClient(getTableView().getItems().get(getIndex())));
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

        loadClients();
        setupSearch();
    }

    private void loadClients() {
        clientList = clientDAO.getAllClients();
        clientsTable.setItems(clientList);
        setupSearch();
    }

    private void setupSearch() {
        FilteredList<Client> filteredData = new FilteredList<>(clientList, b -> true);
        rechercheField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(client -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();

                return client.getNomComplet().toLowerCase().contains(lowerCaseFilter) ||
                        client.getEmail().toLowerCase().contains(lowerCaseFilter);
            });
        });
        clientsTable.setItems(filteredData);
    }

    @FXML
    private void handleAjouterClient() {
        showClientDialog(null);
    }

    private void handleModifierClient(Client client) {
        showClientDialog(client);
    }

    private void handleSupprimerClient(Client client) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer " + client.getNomComplet() + " ?");
        alert.setContentText("Cette action est irréversible.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            clientDAO.deleteClient(client.getId());
            loadClients();
        }
    }

    private void showClientDialog(Client clientToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/hotel/view/client_dialog.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(clientToEdit == null ? "Ajouter Client" : "Modifier Client");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(clientsTable.getScene().getWindow());
            dialogStage.setScene(new Scene(page));

            ClientDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setClient(clientToEdit);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                if (clientToEdit == null) {
                    clientDAO.addClient(controller.getClient());
                } else {
                    clientDAO.updateClient(controller.getClient());
                }
                loadClients();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}