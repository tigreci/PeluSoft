package com.tigreci.pelusoft.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

public class MainController {

    @FXML
    private TableView<?> clientsTable;

    @FXML
    private TableView<?> appointmentsTable;

    @FXML
    private TableView<?> inventoryTable;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        statusLabel.setText("Estado: Listo");
        // TODO: cargar datos desde DAOs
    }

    @FXML
    protected void onNewClient() {
        // TODO: abrir diálogo para nuevo cliente
    }

    @FXML
    protected void onNewAppointment() {
        // TODO: abrir diálogo para nueva cita
    }

    @FXML
    protected void onOpenInventory() {
        // TODO: abrir vista de inventario
    }

    @FXML
    protected void onSync() {
        statusLabel.setText("Estado: Sincronizando...");
        // TODO: invocar servicio de sincronización
        statusLabel.setText("Estado: Listo");
    }

    @FXML
    protected void onExit() {
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
    }

    @FXML
    protected void onAbout() {
        // TODO: mostrar dialogo about
    }
}

