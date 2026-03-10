package com.clinic.ui.controllers;

import com.clinic.entity.RendezVous;
import com.clinic.service.RendezVousService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class RendezVousController implements Initializable {

    private static final Logger LOGGER = Logger.getLogger(RendezVousController.class.getName());

    private final RendezVousService rendezVousService = new RendezVousService();
    private final ObservableList<RendezVous> master = FXCollections.observableArrayList();
    private final ObservableList<RendezVous> items = FXCollections.observableArrayList();

    @FXML
    private TableView<RendezVous> rvTable;
    @FXML
    private TableColumn<RendezVous, Long> colId;
    @FXML
    private TableColumn<RendezVous, String> colDate;
    @FXML
    private TableColumn<RendezVous, String> colPatient;
    @FXML
    private TableColumn<RendezVous, String> colMedecin;

    @FXML
    private DatePicker filterDate;
    @FXML
    private TextField filterText;

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        if (colDate != null) colDate.setCellValueFactory(c -> {
            RendezVous rv = c.getValue();
            String s = rv.getDate() == null ? "" : rv.getDate().toString();
            if (rv.getHeure() != null) s += " " + rv.getHeure().toString();
            return new javafx.beans.property.SimpleStringProperty(s);
        });

        if (colPatient != null) colPatient.setCellValueFactory(c -> {
            if (c.getValue().getPatient() == null) return new javafx.beans.property.SimpleStringProperty("");
            String name = c.getValue().getPatient().getNom() + " " + c.getValue().getPatient().getPrenom();
            return new javafx.beans.property.SimpleStringProperty(name);
        });

        if (colMedecin != null) colMedecin.setCellValueFactory(c -> {
            if (c.getValue().getMedecin() == null) return new javafx.beans.property.SimpleStringProperty("");
            String m = c.getValue().getMedecin().getNom();
            if (c.getValue().getMedecin().getSpecialite() != null) m += " (" + c.getValue().getMedecin().getSpecialite() + ")";
            return new javafx.beans.property.SimpleStringProperty(m);
        });

        rvTable.setItems(items);
        load();
    }

    private void load() {
        try {
            List<RendezVous> list = rendezVousService.findAll();
            master.setAll(list);
            items.setAll(master);
        } catch (Exception e) {
            showError("Erreur lors du chargement des rendez-vous", e);
        }
    }

    @FXML
    private void applyFilter() {
        java.time.LocalDate d = filterDate.getValue();
        String txt = filterText.getText() != null ? filterText.getText().trim().toLowerCase() : "";

        List<RendezVous> filtered = master.stream().filter(rv -> {
            boolean okDate = (d == null) || (rv.getDate() != null && rv.getDate().equals(d));
            if (!txt.isEmpty()) {
                String patient = rv.getPatient() != null ? (rv.getPatient().getNom() + " " + rv.getPatient().getPrenom()).toLowerCase() : "";
                String medecin = rv.getMedecin() != null ? rv.getMedecin().getNom().toLowerCase() : "";
                String specialite = rv.getMedecin() != null && rv.getMedecin().getSpecialite() != null ? rv.getMedecin().getSpecialite().toLowerCase() : "";
                boolean match = patient.contains(txt) || medecin.contains(txt) || specialite.contains(txt);
                return okDate && match;
            }
            return okDate;
        }).collect(Collectors.toList());

        items.setAll(filtered);
    }

    @FXML
    private void clearFilter() {
        filterDate.setValue(null);
        filterText.clear();
        items.setAll(master);
    }

    @FXML
    private void add() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/rendezvous_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = com.clinic.ui.MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            RendezVousFormController controller = loader.getController();
            controller.setStage(stage);

            stage.showAndWait();
            load();
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire de rendez-vous", e);
        }
    }

    @FXML
    private void edit() {
        RendezVous selected = rvTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner un rendez-vous à modifier.");
            a.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/rendezvous_form.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            // attacher au primaryStage
            Stage owner = com.clinic.ui.MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);

            RendezVousFormController controller = loader.getController();
            controller.setStage(stage);
            controller.setRendezVous(selected);

            stage.showAndWait();
            load();
        } catch (Exception e) {
            showError("Impossible d'ouvrir le formulaire de modification", e);
        }
    }

    @FXML
    private void delete() {
        RendezVous selected = rvTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Aucune sélection");
            a.setHeaderText(null);
            a.setContentText("Veuillez sélectionner un rendez-vous à supprimer.");
            a.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer le rendez-vous");
        confirm.setContentText("Voulez-vous vraiment supprimer le rendez-vous sélectionné ?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                rendezVousService.delete(selected);
                load();
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Succès");
                info.setHeaderText(null);
                info.setContentText("Rendez-vous supprimé.");
                info.showAndWait();
            } catch (Exception e) {
                showError("Erreur lors de la suppression du rendez-vous", e);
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
