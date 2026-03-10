package com.clinic.ui.controllers;

import com.clinic.entity.Dossier;
import com.clinic.service.DossierService;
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

public class DossierController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(DossierController.class.getName());

    private final DossierService dossierService = new DossierService();
    private final ObservableList<Dossier> items = FXCollections.observableArrayList();

    @FXML
    private TableView<Dossier> dossierTable;
    @FXML
    private TableColumn<Dossier, Long> colId;
    @FXML
    private TableColumn<Dossier, String> colDate;
    @FXML
    private TableColumn<Dossier, String> colPatient;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        if (colDate != null) colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDate() == null ? "" : c.getValue().getDate().toString()));
        if (colPatient != null) colPatient.setCellValueFactory(c -> {
            if (c.getValue().getPatient() == null) return new javafx.beans.property.SimpleStringProperty("");
            return new javafx.beans.property.SimpleStringProperty(c.getValue().getPatient().getNom() + " " + c.getValue().getPatient().getPrenom());
        });

        dossierTable.setItems(items);
        load();
    }

    private void load() {
        try {
            List<Dossier> list = dossierService.findAll();
            items.setAll(list);
        } catch (Exception e) {
            showError("Erreur lors du chargement des dossiers", e);
        }
    }

    @FXML
    private void add() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dossier_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = com.clinic.ui.MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            DossierFormController controller = loader.getController();
            controller.setStage(stage);

            stage.showAndWait();
            load();
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire de dossier", e);
        }
    }

    @FXML
    private void edit() {
        Dossier selected = dossierTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner un dossier à modifier.");
            a.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/dossier_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = com.clinic.ui.MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            DossierFormController controller = loader.getController();
            controller.setStage(stage);
            controller.setDossier(selected);

            stage.showAndWait();
            load();
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire de modification", e);
        }
    }

    @FXML
    private void delete() {
        Dossier selected = dossierTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner un dossier à supprimer.");
            a.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer le dossier");
        confirm.setContentText("Voulez-vous vraiment supprimer le dossier sélectionné ?\nRemarque: la suppression est définitive.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dossierService.delete(selected);
                load();
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Succès");
                info.setHeaderText(null);
                info.setContentText("Dossier supprimé.");
                info.showAndWait();
            } catch (Exception e) {
                showError("Erreur lors de la suppression du dossier", e);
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
