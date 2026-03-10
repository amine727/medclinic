package com.clinic.ui.controllers;

import com.clinic.entity.Medecin;
import com.clinic.service.MedecinService;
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

public class MedecinController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(MedecinController.class.getName());

    private final MedecinService medecinService = new MedecinService();
    private final ObservableList<Medecin> medecins = FXCollections.observableArrayList();

    @FXML
    private TableView<Medecin> medecinTable;
    @FXML
    private TableColumn<Medecin, Long> colId;
    @FXML
    private TableColumn<Medecin, String> colNom;
    @FXML
    private TableColumn<Medecin, String> colSpecialite;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        if (colNom != null) colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        if (colSpecialite != null) colSpecialite.setCellValueFactory(new PropertyValueFactory<>("specialite"));

        medecinTable.setItems(medecins);
        loadMedecins();
    }

    private void loadMedecins() {
        try {
            List<Medecin> list = medecinService.findAll();
            medecins.setAll(list);
        } catch (Exception e) {
            showError("Erreur lors du chargement des médecins", e);
        }
    }

    @FXML
    private void addMedecin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/medecin_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = com.clinic.ui.MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            MedecinFormController controller = loader.getController();
            controller.setStage(stage);

            stage.showAndWait();
            loadMedecins();
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire d'ajout médecin", e);
        }
    }

    @FXML
    private void editMedecin() {
        Medecin selected = medecinTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner un médecin à modifier.");
            a.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/medecin_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = com.clinic.ui.MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            MedecinFormController controller = loader.getController();
            controller.setStage(stage);
            controller.setMedecin(selected);

            stage.showAndWait();
            loadMedecins();
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire de modification médecin", e);
        }
    }

    @FXML
    private void deleteMedecin() {
        Medecin selected = medecinTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner un médecin à supprimer.");
            a.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer le médecin");
        confirm.setContentText("Voulez-vous vraiment supprimer le médecin sélectionné ?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                medecinService.delete(selected);
                loadMedecins();
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Succès");
                info.setHeaderText(null);
                info.setContentText("Médecin supprimé.");
                info.showAndWait();
            } catch (Exception e) {
                showError("Erreur lors de la suppression du médecin", e);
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
