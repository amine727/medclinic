package com.clinic.ui.controllers;

import com.clinic.entity.Facture;
import com.clinic.service.FactureService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FactureController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(FactureController.class.getName());

    private final FactureService factureService = new FactureService();
    private final ObservableList<Facture> items = FXCollections.observableArrayList();

    @FXML
    private TableView<Facture> factureTable;
    @FXML
    private TableColumn<Facture, Long> colId;
    @FXML
    private TableColumn<Facture, String> colDate;
    @FXML
    private TableColumn<Facture, String> colPatient;
    @FXML
    private TableColumn<Facture, Double> colMontant;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        if (colDate != null) colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDate() == null ? "" : c.getValue().getDate().toString()));
        if (colPatient != null) colPatient.setCellValueFactory(c -> {
            if (c.getValue().getPatient() == null) return new javafx.beans.property.SimpleStringProperty("");
            return new javafx.beans.property.SimpleStringProperty(c.getValue().getPatient().getNom() + " " + c.getValue().getPatient().getPrenom());
        });
        if (colMontant != null) colMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));

        factureTable.setItems(items);
        load();
    }

    private void load() {
        try {
            List<Facture> list = factureService.findAll();
            items.setAll(list);
        } catch (Exception e) {
            showError("Erreur lors du chargement des factures", e);
        }
    }

    @FXML
    private void add() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/facture_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = com.clinic.ui.MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            FactureFormController controller = loader.getController();
            controller.setStage(stage);

            stage.showAndWait();
            load();
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire de facture", e);
        }
    }

    @FXML
    private void edit() {
        Facture selected = factureTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner une facture à modifier.");
            a.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/facture_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = com.clinic.ui.MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            FactureFormController controller = loader.getController();
            controller.setStage(stage);
            controller.setFacture(selected);

            stage.showAndWait();
            load();
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire de modification", e);
        }
    }

    @FXML
    private void delete() {
        Facture selected = factureTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner une facture à supprimer.");
            a.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer la facture");
        confirm.setContentText("Voulez-vous vraiment supprimer la facture sélectionnée ?\nRemarque: la suppression est définitive.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                factureService.delete(selected);
                load();
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Succès");
                info.setHeaderText(null);
                info.setContentText("Facture supprimée.");
                info.showAndWait();
            } catch (Exception e) {
                showError("Erreur lors de la suppression de la facture", e);
            }
        }
    }

    private void showError(String message, Exception e) {
        LOGGER.log(Level.SEVERE, message, e);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(message);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }
}
