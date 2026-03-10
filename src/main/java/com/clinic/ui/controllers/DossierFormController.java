package com.clinic.ui.controllers;

import com.clinic.entity.Dossier;
import com.clinic.entity.Patient;
import com.clinic.service.DossierService;
import com.clinic.service.PatientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class DossierFormController {

    @FXML
    private ComboBox<Patient> patientCombo;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextArea observationsArea;

    private DossierService dossierService = new DossierService();
    private PatientService patientService = new PatientService();

    private ObservableList<Patient> patients = FXCollections.observableArrayList();
    private Dossier dossier;
    private Stage stage;

    public void setStage(Stage stage) { this.stage = stage; }

    @FXML
    private void initialize(){
        List<Patient> list = patientService.findAll();
        if(list!=null) patients.setAll(list);
        patientCombo.setItems(patients);
        patientCombo.setConverter(new javafx.util.StringConverter<Patient>(){
            @Override public String toString(Patient p){ if(p==null) return ""; return p.getNom()+" "+p.getPrenom(); }
            @Override public Patient fromString(String s){ return null; }
        });
    }

    public void setDossier(Dossier d){ this.dossier = d; if(d!=null){ if(d.getPatient()!=null) patientCombo.getSelectionModel().select(d.getPatient()); if(d.getDate()!=null) datePicker.setValue(d.getDate()); observationsArea.setText(d.getObservations()); }}

    @FXML
    private void save(){
        Patient p = patientCombo.getSelectionModel().getSelectedItem();
        if(p==null){ showErr("Sélection patient requise"); return; }
        if(dossier==null) dossier = new Dossier();
        dossier.setPatient(p);
        dossier.setDate(datePicker.getValue()!=null?datePicker.getValue(): LocalDate.now());
        dossier.setObservations(observationsArea.getText()!=null?observationsArea.getText():"");
        if(dossier.getId()==null) dossierService.save(dossier); else dossierService.update(dossier);
        if(stage!=null) stage.close();
    }

    @FXML private void close(){ if(stage!=null) stage.close(); }
    private void showErr(String msg){ Alert a=new Alert(Alert.AlertType.ERROR); a.setTitle("Erreur"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait(); }
}

