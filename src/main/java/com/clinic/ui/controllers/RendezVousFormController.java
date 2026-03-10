package com.clinic.ui.controllers;

import com.clinic.entity.Medecin;
import com.clinic.entity.Patient;
import com.clinic.entity.RendezVous;
import com.clinic.service.MedecinService;
import com.clinic.service.PatientService;
import com.clinic.service.RendezVousService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.io.StringWriter;

public class RendezVousFormController {

    @FXML
    private DatePicker datePicker;
    @FXML
    private Spinner<LocalTime> heureSpinner;
    @FXML
    private ComboBox<Patient> patientCombo;
    @FXML
    private ComboBox<Medecin> medecinCombo;

    private RendezVousService rendezVousService = new RendezVousService();
    private PatientService patientService = new PatientService();
    private MedecinService medecinService = new MedecinService();

    private ObservableList<Patient> patients = FXCollections.observableArrayList();
    private ObservableList<Medecin> medecins = FXCollections.observableArrayList();

    private RendezVous rendezVous;
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private void initialize() {
        // charger listes
        List<Patient> listP = patientService.findAll();
        if (listP != null) patients.setAll(listP);
        patientCombo.setItems(patients);

        List<Medecin> listM = medecinService.findAll();
        if (listM != null) medecins.setAll(listM);
        medecinCombo.setItems(medecins);

        // spinner d'heure : pas 15 minutes, valeurs de 00:00 à 23:45
        SpinnerValueFactory<LocalTime> valueFactory = new SpinnerValueFactory<LocalTime>() {
            private LocalTime defaultValue = LocalTime.of(9, 0);

            @Override
            public void decrement(int steps) {
                LocalTime current = getValue();
                if (current == null) current = defaultValue;
                setValue(current.minusMinutes(15L * steps));
            }

            @Override
            public void increment(int steps) {
                LocalTime current = getValue();
                if (current == null) current = defaultValue;
                setValue(current.plusMinutes(15L * steps));
            }
        };
        // valeur initiale
        valueFactory.setValue(LocalTime.of(9, 0));
        heureSpinner.setValueFactory(valueFactory);

        // rendre non éditable et formatter l'affichage (utiliser uniquement le spinner)
        heureSpinner.setEditable(false);
        TextFormatter<LocalTime> tf = new TextFormatter<>(new javafx.util.StringConverter<LocalTime>() {
            @Override
            public String toString(LocalTime time) {
                return time == null ? "" : time.format(DateTimeFormatter.ofPattern("HH:mm"));
            }

            @Override
            public LocalTime fromString(String string) {
                if (string == null || string.isBlank()) return null;
                try {
                    return LocalTime.parse(string);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        hourSpinnerEditorBind(heureSpinner, tf);

        // DatePicker : désactiver les dates passées
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    // restaurer style/état par défaut pour cellules vides
                    setDisable(false);
                    setStyle("");
                    return;
                }
                if (date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #EEEEEE;");
                }
            }
        });

        // afficher une représentation lisible
        patientCombo.setConverter(new javafx.util.StringConverter<Patient>() {
            @Override
            public String toString(Patient p) {
                if (p == null) return "";
                return p.getNom() + " " + p.getPrenom();
            }

            @Override
            public Patient fromString(String string) {
                return null;
            }
        });

        medecinCombo.setConverter(new javafx.util.StringConverter<Medecin>() {
            @Override
            public String toString(Medecin m) {
                if (m == null) return "";
                return m.getNom() + " (" + (m.getSpecialite() != null ? m.getSpecialite() : "") + ")";
            }

            @Override
            public Medecin fromString(String string) {
                return null;
            }
        });
    }

    // helper to bind spinner editor to textformatter
    private void hourSpinnerEditorBind(Spinner<LocalTime> spinner, TextFormatter<LocalTime> tf) {
        // set initial text
        if (spinner.getValue() != null) {
            spinner.getEditor().setText(spinner.getValue().format(DateTimeFormatter.ofPattern("HH:mm")));
        }
        spinner.getEditor().textProperty().addListener((obs, oldText, newText) -> {
            LocalTime t = null;
            try {
                if (newText != null && !newText.isBlank()) t = LocalTime.parse(newText);
            } catch (DateTimeParseException ignored) {}
            tf.setValue(t);
        });

        tf.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) spinner.getValueFactory().setValue(newV);
        });

        spinner.getEditor().setTextFormatter(tf);
    }

    public void setRendezVous(RendezVous rv) {
        this.rendezVous = rv;
        if (rv != null) {
            if (rv.getDate() != null) datePicker.setValue(rv.getDate());
            if (rv.getHeure() != null) heureSpinner.getValueFactory().setValue(rv.getHeure());
            if (rv.getPatient() != null) patientCombo.getSelectionModel().select(rv.getPatient());
            if (rv.getMedecin() != null) medecinCombo.getSelectionModel().select(rv.getMedecin());
        }
    }

    @FXML
    private void save() {
        if (datePicker.getValue() == null) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Validation");
            a.setHeaderText("Date requise");
            a.setContentText("La date du rendez-vous est obligatoire.");
            a.showAndWait();
            return;
        }

        LocalDate selectedDate = datePicker.getValue();
        LocalDate today = LocalDate.now();
        if (selectedDate.isBefore(today)) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Validation");
            a.setHeaderText("Date invalide");
            a.setContentText("La date du rendez-vous ne peut pas être dans le passé.");
            a.showAndWait();
            return;
        }

        LocalTime heure = null;
        try {
            heure = heureSpinner.getValue();
        } catch (Exception ex) {
            // ignore
        }
        if (heure == null) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Validation");
            a.setHeaderText("Heure requise");
            a.setContentText("Veuillez saisir une heure pour le rendez-vous.");
            a.showAndWait();
            return;
        }

        // si la date est aujourd'hui, l'heure ne doit pas être dans le passé
        if (selectedDate.equals(today) && heure.isBefore(LocalTime.now())) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Validation");
            a.setHeaderText("Heure passée");
            a.setContentText("Vous ne pouvez pas prendre un rendez-vous pour une heure déjà passée aujourd'hui.");
            a.showAndWait();
            return;
        }

        Patient selectedPatient = patientCombo.getSelectionModel().getSelectedItem();
        Medecin selectedMedecin = medecinCombo.getSelectionModel().getSelectedItem();

        if (selectedPatient == null || selectedMedecin == null) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Validation");
            a.setHeaderText("Sélection requise");
            a.setContentText("Veuillez sélectionner un patient et un médecin.");
            a.showAndWait();
            return;
        }

        Long excludeId = rendezVous != null ? rendezVous.getId() : null;

        // Vérifier conflit pour le même médecin dans une fenêtre de +-30 minutes
        int minutesWindow = 30;
        if (rendezVousService.existsConflictWithin(selectedMedecin.getId(), selectedDate, heure, minutesWindow, excludeId)) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Conflit");
            a.setHeaderText("Créneau trop proche");
            a.setContentText("Le médecin a déjà un rendez-vous dans un intervalle de ±30 minutes autour de cette heure. Choisissez un autre horaire.");
            a.showAndWait();
            return;
        }

        // Vérifier conflit pour le même patient dans une fenêtre de +-30 minutes
        if (rendezVousService.existsPatientConflictWithin(selectedPatient.getId(), selectedDate, heure, minutesWindow, excludeId)) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Conflit");
            a.setHeaderText("Créneau trop proche pour le patient");
            a.setContentText("Ce patient a déjà un rendez-vous dans un intervalle de ±30 minutes autour de cette heure.");
            a.showAndWait();
            return;
        }

        // sauvegarde
        if (rendezVous == null) rendezVous = new RendezVous();
        rendezVous.setDate(selectedDate);
        rendezVous.setHeure(heure);
        rendezVous.setPatient(selectedPatient);
        rendezVous.setMedecin(selectedMedecin);

        try {
            if (rendezVous.getId() == null) rendezVousService.save(rendezVous); else rendezVousService.update(rendezVous);
        } catch (Exception e) {
            // afficher alerte avec stacktrace pour debug
            Alert err = new Alert(Alert.AlertType.ERROR);
            err.setTitle("Erreur de sauvegarde");
            err.setHeaderText("Erreur lors de l'enregistrement du rendez-vous");
            err.setContentText(e.getMessage());

            StringWriter sw = new StringWriter();
            e.printStackTrace(new java.io.PrintWriter(sw));
            javafx.scene.control.TextArea ta = new javafx.scene.control.TextArea(sw.toString());
            ta.setEditable(false);
            ta.setWrapText(true);
            ta.setMaxWidth(Double.MAX_VALUE);
            ta.setMaxHeight(Double.MAX_VALUE);
            javafx.scene.layout.GridPane.setVgrow(ta, javafx.scene.layout.Priority.ALWAYS);
            javafx.scene.layout.GridPane.setHgrow(ta, javafx.scene.layout.Priority.ALWAYS);

            javafx.scene.layout.GridPane expContent = new javafx.scene.layout.GridPane();
            expContent.setMaxWidth(Double.MAX_VALUE);
            expContent.add(new javafx.scene.control.Label("Détails de l'exception :"), 0, 0);
            expContent.add(ta, 0, 1);

            err.getDialogPane().setExpandableContent(expContent);
            err.showAndWait();
            return;
        }

        // notification non-bloquante via ControlsFX
        try {
            org.controlsfx.control.Notifications.create()
                    .owner(stage)
                    .title("Succès")
                    .text("Rendez-vous enregistré !")
                    .showInformation();
        } catch (Exception e) {
            // fallback modal si ControlsFX indisponible
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Succès");
            info.setHeaderText(null);
            info.setContentText("Rendez-vous enregistré !");
            info.showAndWait();
        }

        if (stage != null) stage.close();
    }

    @FXML
    private void close() {
        if (stage != null) stage.close();
    }
}
