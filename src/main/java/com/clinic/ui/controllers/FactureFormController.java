package com.clinic.ui.controllers;

import com.clinic.entity.Facture;
import com.clinic.entity.Patient;
import com.clinic.service.FactureService;
import com.clinic.service.PatientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class FactureFormController {

    @FXML
    private ComboBox<Patient> patientCombo;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField montantField;

    private FactureService factureService = new FactureService();
    private PatientService patientService = new PatientService();

    private ObservableList<Patient> patients = FXCollections.observableArrayList();
    private Facture facture;
    private Stage stage;

    public void setStage(Stage stage) { this.stage = stage; }

    @FXML
    private void initialize() {
        List<Patient> list = patientService.findAll();
        if (list != null) patients.setAll(list);
        patientCombo.setItems(patients);
        patientCombo.setConverter(new javafx.util.StringConverter<Patient>(){
            @Override public String toString(Patient p){ if(p==null) return ""; return p.getNom()+" "+p.getPrenom(); }
            @Override public Patient fromString(String s){ return null; }
        });
    }

    public void setFacture(Facture f){ this.facture = f; if(f!=null){ if(f.getPatient()!=null) patientCombo.getSelectionModel().select(f.getPatient()); if(f.getDate()!=null) datePicker.setValue(f.getDate()); montantField.setText(String.valueOf(f.getMontant())); }}

    @FXML
    private void save(){
        Patient p = patientCombo.getSelectionModel().getSelectedItem();
        if(p==null){ showErr("Sélection patient requise"); return; }
        String mtxt = montantField.getText()!=null?montantField.getText().trim():"";
        double m=0;
        try{ m = Double.parseDouble(mtxt); if(m<0) throw new NumberFormatException(); } catch(Exception ex){ showErr("Montant invalide"); return; }

        if(facture==null) facture = new Facture();
        facture.setPatient(p);
        facture.setDate(datePicker.getValue()!=null?datePicker.getValue(): LocalDate.now());
        facture.setMontant(m);

        if(facture.getId()==null) factureService.save(facture); else factureService.update(facture);
        if(stage!=null) stage.close();
    }

    @FXML
    private void close(){ if(stage!=null) stage.close(); }

    private void showErr(String msg){ Alert a=new Alert(Alert.AlertType.ERROR); a.setTitle("Erreur"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait(); }
}

