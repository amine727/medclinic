package com.clinic.ui.controllers;

import com.clinic.entity.Patient;
import com.clinic.entity.RendezVous;
import com.clinic.service.FactureService;
import com.clinic.service.MedecinService;
import com.clinic.service.PatientService;
import com.clinic.service.RendezVousService;
import com.clinic.ui.MainApp;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class HomeController {

    private static final Logger LOGGER = Logger.getLogger(HomeController.class.getName());

    @FXML
    private Label patientsCount;
    @FXML
    private Label medecinsCount;
    @FXML
    private Label rdvCount;
    @FXML
    private Label facturesCount;

    // labels présents dans home.fxml (hero)
    @FXML
    private Label lastPatient;
    @FXML
    private Label todayRdv;

    @FXML
    private LineChart<String, Number> miniChart;

    @FXML
    private ListView<String> recentList;

    @FXML
    private Button btnAddPatient;
    @FXML
    private Button btnNewRdv;
    @FXML
    private Button btnNewFacture;

    // containers pour animations
    @FXML
    private VBox heroLeft;
    @FXML
    private GridPane statsGrid;

    private final PatientService patientService = new PatientService();
    private final MedecinService medecinService = new MedecinService();
    private final RendezVousService rendezVousService = new RendezVousService();
    private final FactureService factureService = new FactureService();

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    @FXML
    public void initialize() {
        try {
            // initial animations: hide elements until we have data
            if (heroLeft != null) {
                heroLeft.setOpacity(0);
                heroLeft.setTranslateY(8);
            }
            if (statsGrid != null) {
                statsGrid.setOpacity(0);
                statsGrid.setTranslateY(8);
            }

            loadDashboardData();

            // actions rapides (ouvertures de vues modales)
            if (btnAddPatient != null) btnAddPatient.setOnAction(e -> openModal("/views/patient_form.fxml"));
            if (btnNewRdv != null) btnNewRdv.setOnAction(e -> openModal("/views/rendezvous_form.fxml"));
            if (btnNewFacture != null) btnNewFacture.setOnAction(e -> openModal("/views/facture_form.fxml"));
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Erreur pendant l'initialisation du HomeController", ex);
        }
    }

    private void applyIntroAnimations() {
        Platform.runLater(() -> {
            try {
                if (heroLeft != null) {
                    FadeTransition ft = new FadeTransition(Duration.millis(450), heroLeft);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    TranslateTransition tt = new TranslateTransition(Duration.millis(450), heroLeft);
                    tt.setFromY(8);
                    tt.setToY(0);
                    ft.play();
                    tt.play();
                }
                if (statsGrid != null) {
                    FadeTransition ft2 = new FadeTransition(Duration.millis(550), statsGrid);
                    ft2.setFromValue(0);
                    ft2.setToValue(1);
                    TranslateTransition tt2 = new TranslateTransition(Duration.millis(550), statsGrid);
                    tt2.setFromY(8);
                    tt2.setToY(0);
                    ft2.play();
                    tt2.play();
                }
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Erreur animation intro", e);
            }
        });
    }

    private void openModal(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.initModality(Modality.WINDOW_MODAL);
            Stage owner = MainApp.getPrimaryStage();
            if (owner != null) stage.initOwner(owner);
            stage.showAndWait();

            // recharger les données du dashboard après fermeture
            loadDashboardData();
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Impossible d'ouvrir la fenêtre modale: " + fxmlPath, ex);
        }
    }

    private void loadDashboardData() {
        Task<Void> task = new Task<>() {
            List<Patient> patients;
            List<?> medecins;
            List<RendezVous> rdvs;
            List<?> factures;

            @Override
            protected Void call() {
                patients = patientService.findAll();
                medecins = medecinService.findAll();
                rdvs = rendezVousService.findAll();
                factures = factureService.findAll();
                return null;
            }

            @Override
            protected void succeeded() {
                Platform.runLater(() -> {
                    try {
                        if (patientsCount != null) patientsCount.setText(String.valueOf(patients.size()));
                        if (medecinsCount != null) medecinsCount.setText(String.valueOf(medecins.size()));
                        if (rdvCount != null) rdvCount.setText(String.valueOf(rdvs.size()));
                        if (facturesCount != null) facturesCount.setText(String.valueOf(factures.size()));

                        // hero small metrics
                        if (lastPatient != null) {
                            if (!patients.isEmpty()) {
                                Patient p = patients.stream().max((a, b) -> Long.compare(a.getId(), b.getId())).orElse(null);
                                lastPatient.setText(p != null ? p.getNom() + " " + p.getPrenom() : "—");
                            } else lastPatient.setText("—");
                        }

                        if (todayRdv != null) {
                            long todayCount = rdvs.stream()
                                    .filter(rv -> rv.getDateHeure() != null && rv.getDateHeure().toLocalDate().equals(LocalDate.now()))
                                    .count();
                            todayRdv.setText(String.valueOf(todayCount));
                        }

                        // mini chart: afficher nombre de RDV par jour (dernier 7 jours)
                        if (miniChart != null) {
                            Map<LocalDate, Long> counts = new TreeMap<>();
                            LocalDate today = LocalDate.now();
                            for (int i = 6; i >= 0; i--) {
                                counts.put(today.minusDays(i), 0L);
                            }

                            rdvs.stream()
                                    .filter(rv -> rv.getDateHeure() != null)
                                    .forEach(rv -> {
                                        LocalDate d = rv.getDateHeure().toLocalDate();
                                        if (counts.containsKey(d)) counts.put(d, counts.get(d) + 1);
                                    });

                            XYChart.Series<String, Number> series = new XYChart.Series<>();
                            counts.forEach((date, cnt) -> series.getData().add(new XYChart.Data<>(date.format(SHORT_DATE), cnt)));

                            miniChart.getData().clear();
                            miniChart.getData().add(series);
                        }

                        // recent list: prochains rendez-vous (triés ascendant)
                        if (recentList != null) {
                            List<String> recent = rdvs.stream()
                                    .filter(rv -> rv.getDateHeure() != null)
                                    .filter(rv -> rv.getDateHeure().isAfter(LocalDateTime.now().minusDays(1)))
                                    .sorted((a, b) -> a.getDateHeure().compareTo(b.getDateHeure()))
                                    .limit(8)
                                    .map(rv -> {
                                        String dt = rv.getDateHeure().format(DATE_TIME);
                                        String patientName = rv.getPatient() != null ? rv.getPatient().getNom() + " " + rv.getPatient().getPrenom() : "(patient)";
                                        String med = rv.getMedecin() != null ? rv.getMedecin().getNom() : "(médecin)";
                                        String motif = rv.getMotif() != null ? rv.getMotif() : "";
                                        return dt + " — " + patientName + " / Dr " + med + " — " + motif;
                                    })
                                    .collect(Collectors.toList());
                            recentList.setItems(FXCollections.observableArrayList(recent));
                        }

                        // animations d'intro
                        applyIntroAnimations();

                    } catch (Exception e) {
                        LOGGER.log(Level.SEVERE, "Erreur lors de la mise à jour de l'UI du dashboard", e);
                    }
                });
            }

            @Override
            protected void failed() {
                Throwable ex = getException();
                LOGGER.log(Level.SEVERE, "Erreur lors du chargement des données du dashboard", ex);
            }
        };

        Thread th = new Thread(task, "home-data-loader");
        th.setDaemon(true);
        th.start();
    }
}
