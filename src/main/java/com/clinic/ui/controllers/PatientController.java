package com.clinic.ui.controllers;

import com.clinic.entity.Patient;
import com.clinic.service.PatientService;
import com.clinic.ui.MainApp;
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

public class PatientController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(PatientController.class.getName());

    private final PatientService patientService = new PatientService();
    private final ObservableList<Patient> patients = FXCollections.observableArrayList();

    @FXML
    private TableView<Patient> patientTable;

    // Colonnes définies dans patient_view.fxml
    @FXML
    private TableColumn<Patient, Long> colId;
    @FXML
    private TableColumn<Patient, String> colNom;
    @FXML
    private TableColumn<Patient, String> colPrenom;
    @FXML
    private TableColumn<Patient, String> colEmail;
    @FXML
    private TableColumn<Patient, String> colTelephone;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // configurer les colonnes
        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        if (colNom != null) colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        if (colPrenom != null) colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        if (colEmail != null) colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        if (colTelephone != null) colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        patientTable.setItems(patients);
        loadPatients();
    }

    private void loadPatients() {
        try {
            List<Patient> list = patientService.findAll();
            patients.setAll(list);
        } catch (Exception e) {
            showError("Erreur lors du chargement des patients", e);
        }
    }

    @FXML
    private void addPatient() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/patient_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage pour éviter fenêtre non-attachée
            Stage owner = MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            PatientFormController controller = loader.getController();
            controller.setStage(stage);

            stage.showAndWait();
            loadPatients(); // recharger après ajout
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire d'ajout", e);
        }
    }

    @FXML
    private void editPatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner un patient à modifier.");
            a.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/patient_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            PatientFormController controller = loader.getController();
            controller.setStage(stage);
            controller.setPatient(selected);

            stage.showAndWait();
            loadPatients(); // recharger après modification
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire de modification", e);
        }
    }

    @FXML
    private void deletePatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner un patient à supprimer.");
            a.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer le patient");
        confirm.setContentText("Voulez-vous vraiment supprimer le patient sélectionné ?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                patientService.delete(selected);
                loadPatients();
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Succès");
                info.setHeaderText(null);
                info.setContentText("Patient supprimé.");
                info.showAndWait();
            } catch (Exception e) {
                showError("Erreur lors de la suppression du patient", e);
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
