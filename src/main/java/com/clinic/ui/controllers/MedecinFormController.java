package com.clinic.ui.controllers;

import com.clinic.entity.Medecin;
import com.clinic.service.MedecinService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class MedecinFormController {

    @FXML
    private TextField nomField;
    @FXML
    private TextField specialiteField;

    private MedecinService medecinService = new MedecinService();
    private Medecin medecin;
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setMedecin(Medecin medecin) {
        this.medecin = medecin;
        if (medecin != null) {
            nomField.setText(medecin.getNom());
            specialiteField.setText(medecin.getSpecialite());
        }
    }

    @FXML
    private void saveMedecin() {
        String nom = nomField.getText() != null ? nomField.getText().trim() : "";
        String specialite = specialiteField.getText() != null ? specialiteField.getText().trim() : "";

        if (nom.isEmpty()) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Validation");
            a.setHeaderText("Nom requis");
            a.setContentText("Le nom du médecin est obligatoire.");
            a.showAndWait();
            return;
        }

        if (medecin == null) medecin = new Medecin();
        medecin.setNom(nom);
        medecin.setSpecialite(specialite);

        if (medecin.getId() == null) medecinService.save(medecin); else medecinService.update(medecin);

        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Succès");
        info.setHeaderText(null);
        info.setContentText("Médecin enregistré !");
        info.showAndWait();

        if (stage != null) stage.close();
    }

    @FXML
    private void closeForm() {
        if (stage != null) stage.close();
    }
}

