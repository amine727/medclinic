package com.clinic.ui.controllers;

import com.clinic.entity.Patient;
import com.clinic.service.PatientService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.regex.Pattern;

public class PatientFormController {

    @FXML
    private TextField nomField;
    @FXML
    private TextField prenomField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField telephoneField;

    private PatientService patientService = new PatientService();
    private Patient patient; // patient à modifier (null si ajout)

    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
        if (patient != null) {
            nomField.setText(patient.getNom());
            prenomField.setText(patient.getPrenom());
            emailField.setText(patient.getEmail());
            telephoneField.setText(patient.getTelephone());
        }
    }

    @FXML
    private void savePatient() {
        // Validation: nom et prénom obligatoires
        String nom = nomField.getText() != null ? nomField.getText().trim() : "";
        String prenom = prenomField.getText() != null ? prenomField.getText().trim() : "";
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String telephone = telephoneField.getText() != null ? telephoneField.getText().trim() : "";

        if (nom.isEmpty() || prenom.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Validation");
            alert.setHeaderText("Champs requis manquants");
            alert.setContentText("Le nom et le prénom sont obligatoires.");
            alert.showAndWait();
            return;
        }

        // Validation email basique si renseigné
        if (!email.isEmpty()) {
            // simple regex pour validité basique
            Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Validation");
                alert.setHeaderText("Email invalide");
                alert.setContentText("Veuillez saisir une adresse email valide ou laisser le champ vide.");
                alert.showAndWait();
                return;
            }
        }

        // Validation telephone basique si renseigné
        if (!telephone.isEmpty()) {
            Pattern PHONE_PATTERN = Pattern.compile("^[+0-9 ()-]{8,15}$");
            if (!PHONE_PATTERN.matcher(telephone).matches()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Validation");
                alert.setHeaderText("Téléphone invalide");
                alert.setContentText("Veuillez saisir un numéro de téléphone valide (chiffres, espaces, +, -).");
                alert.showAndWait();
                return;
            }
        }

        if (patient == null) {
            patient = new Patient();
        }

        patient.setNom(nom);
        patient.setPrenom(prenom);
        patient.setEmail(email);
        patient.setTelephone(telephone);

        if (patient.getId() == null) {
            patientService.save(patient);
        } else {
            patientService.update(patient);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText("Patient enregistré !");
        alert.showAndWait();

        // fermer la fenêtre proprement
        if (stage != null) {
            stage.close();
        } else {
            // fallback : fermer la fenêtre via un Node si stage non fourni
            // (dans la majeure partie des cas stage est fourni par le contrôleur appelant)
            // rien d'autre à faire ici
        }
    }

    @FXML
    private void closeForm() {
        if (stage != null) {
            stage.close();
        }
    }
}
