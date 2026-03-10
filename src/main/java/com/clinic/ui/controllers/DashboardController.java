package com.clinic.ui.controllers;

import com.clinic.service.FactureService;
import com.clinic.service.MedecinService;
import com.clinic.service.PatientService;
import com.clinic.service.RendezVousService;
import com.clinic.ui.MainApp;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML private Button btnToggleSidebar;
    @FXML private VBox sidebar;

    @FXML private Button btnAccueil;
    @FXML private Button btnPatients;
    @FXML private Button btnMedecins;
    @FXML private Button btnRendezVous;
    @FXML private Button btnDossiers;
    @FXML private Button btnFactures;

    @FXML private Label patientsCountLabel;
    @FXML private Label medecinsCountLabel;
    @FXML private Label rvsTodayCountLabel;
    @FXML private Label facturesCountLabel;

    @FXML private BarChart<String, Number> rvChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    private final PatientService patientService = new PatientService();
    private final MedecinService medecinService = new MedecinService();
    private final RendezVousService rendezVousService = new RendezVousService();
    private final FactureService factureService = new FactureService();

    private final Map<Button, String> originalTexts = new HashMap<>();
    private boolean collapsed = false;
    private final double expandedWidth = 200;
    private final double collapsedWidth = 60;

    private final DateTimeFormatter labelFormatter = DateTimeFormatter.ofPattern("dd/MM");

    @FXML
    public void initialize() {
        // mettre Accueil actif par défaut
        setActive(btnAccueil);

        // stocker les textes originaux des boutons
        storeOriginalTexts();

        // charger et animer les stats (exécuté dans FX thread)
        Platform.runLater(this::loadAndAnimateStats);
    }

    private void storeOriginalTexts() {
        originalTexts.put(btnAccueil, btnAccueil.getText());
        originalTexts.put(btnPatients, btnPatients.getText());
        originalTexts.put(btnMedecins, btnMedecins.getText());
        originalTexts.put(btnRendezVous, btnRendezVous.getText());
        originalTexts.put(btnDossiers, btnDossiers.getText());
        originalTexts.put(btnFactures, btnFactures.getText());
    }

    @FXML
    private void toggleSidebar(ActionEvent event) {
        // prepare buttons array
        Button[] buttons = new Button[]{btnAccueil, btnPatients, btnMedecins, btnRendezVous, btnDossiers, btnFactures};

        // fade out buttons
        Timeline fadeOut = new Timeline();
        for (Button b : buttons) {
            if (b == null) continue;
            fadeOut.getKeyFrames().add(new KeyFrame(Duration.millis(120), new KeyValue(b.opacityProperty(), 0)));
        }

        fadeOut.setOnFinished(e -> {
            // toggle collapsed state and adjust texts
            if (!collapsed) {
                sidebar.getStyleClass().add("collapsed");
                sidebar.setMinWidth(collapsedWidth);
                for (Map.Entry<Button, String> entry : originalTexts.entrySet()) {
                    Button b = entry.getKey();
                    String full = entry.getValue();
                    b.setText(extractEmoji(full));
                }
            } else {
                sidebar.getStyleClass().remove("collapsed");
                sidebar.setMinWidth(expandedWidth);
                for (Map.Entry<Button, String> entry : originalTexts.entrySet()) {
                    Button b = entry.getKey();
                    b.setText(entry.getValue());
                }
            }

            // animate sidebar width
            double to = collapsed ? expandedWidth : collapsedWidth;
            Timeline widthAnim = new Timeline(new KeyFrame(Duration.millis(250), new KeyValue(sidebar.prefWidthProperty(), to)));
            widthAnim.play();

            // fade in buttons after width animation starts
            Timeline fadeIn = new Timeline();
            for (Button b : buttons) {
                if (b == null) continue;
                b.setOpacity(0);
                fadeIn.getKeyFrames().add(new KeyFrame(Duration.millis(200), new KeyValue(b.opacityProperty(), 1)));
            }
            // small delay to make effect smoother
            fadeIn.setDelay(Duration.millis(80));
            fadeIn.play();

            collapsed = !collapsed;
        });

        fadeOut.play();
    }

    private String extractEmoji(String text) {
        if (text == null) return "";
        // split on two spaces which we used between emoji and label
        if (text.contains("  ")) return text.split("  ")[0];
        // fallback: first token
        if (text.contains(" ")) return text.split(" ")[0];
        return text;
    }

    private void loadAndAnimateStats() {
        try {
            int pCount = patientService.findAll().size();
            int mCount = medecinService.findAll().size();
            int rvToday = (int) rendezVousService.findAll().stream()
                    .filter(rv -> rv.getDate() != null && rv.getDate().equals(LocalDate.now()))
                    .count();
            int fCount = factureService.findAll().size();

            animateLabel(patientsCountLabel, pCount);
            animateLabel(medecinsCountLabel, mCount);
            animateLabel(rvsTodayCountLabel, rvToday);
            animateLabel(facturesCountLabel, fCount);

            populateRvChart();
        } catch (Exception e) {
            // si erreur, afficher 0 et ne pas casser l'UI
            patientsCountLabel.setText("0");
            medecinsCountLabel.setText("0");
            rvsTodayCountLabel.setText("0");
            facturesCountLabel.setText("0");
        }
    }

    private void populateRvChart() {
        // compute counts for last 7 days
        LocalDate today = LocalDate.now();
        List<LocalDate> days = java.util.stream.IntStream.rangeClosed(0, 6)
                .mapToObj(i -> today.minusDays(6 - i))
                .collect(Collectors.toList());

        List<com.clinic.entity.RendezVous> all = rendezVousService.findAll();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Rendez-vous");

        // build series and prepare data entries
        for (LocalDate d : days) {
            long count = all.stream().filter(rv -> d.equals(rv.getDate())).count();
            String label = d.format(labelFormatter);
            XYChart.Data<String, Number> data = new XYChart.Data<>(label, count);
            series.getData().add(data);

            // when node for the data is created, style and add tooltip + animation
            final String tooltipText = label + " : " + count;
            final long value = count;
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    // color the bar
                    newNode.setStyle("-fx-bar-fill: #2D79C7;");

                    // install tooltip
                    Tooltip t = new Tooltip(tooltipText);
                    Tooltip.install(newNode, t);

                    // animate scaleY from 0 to 1
                    newNode.setScaleY(0);
                    ScaleTransition st = new ScaleTransition(Duration.millis(400), newNode);
                    st.setFromY(0);
                    st.setToY(1);
                    st.play();
                }
            });
        }

        // update chart on FX thread
        Platform.runLater(() -> {
            rvChart.getData().setAll(series);
            xAxis.setCategories(FXCollections.observableArrayList(days.stream().map(labelFormatter::format).collect(Collectors.toList())));
            // adjust yAxis upper bound for better spacing
            int max = series.getData().stream().mapToInt(d -> d.getYValue().intValue()).max().orElse(5);
            yAxis.setAutoRanging(false);
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(Math.max(5, max + 2));
            yAxis.setTickUnit(Math.max(1, (yAxis.getUpperBound() / 5)));
        });
    }

    private void animateLabel(Label label, int target) {
        Timeline timeline = new Timeline();
        KeyValue kv = new KeyValue(label.textProperty(), String.valueOf(target));
        // Instead of animating text directly, interpolate integer values
        KeyFrame kf = new KeyFrame(Duration.millis(700), ae -> {
            // brute set final value
            label.setText(String.valueOf(target));
        });
        timeline.getKeyFrames().add(kf);

        // For smoother effect, increment numbers
        final int start = 0;
        if (target <= 0) { label.setText("0"); return; }
        int frames = 20;
        for (int i = 1; i <= frames; i++) {
            int value = (int) Math.round(start + (target - start) * (i / (double) frames));
            KeyFrame k = new KeyFrame(Duration.millis(i * 35), evt -> label.setText(String.valueOf(value)));
            timeline.getKeyFrames().add(k);
        }
        timeline.play();
    }

    @FXML
    private void openPatients(ActionEvent event) {
        MainApp.showView("patient_view.fxml");
        setActive(btnPatients);
    }

    @FXML
    private void openMedecins(ActionEvent event) {
        MainApp.showView("medecin_view.fxml");
        setActive(btnMedecins);
    }

    @FXML
    private void openRendezVous(ActionEvent event) {
        MainApp.showView("rendezvous_view.fxml");
        setActive(btnRendezVous);
    }

    @FXML
    private void openDossiers(ActionEvent event) {
        MainApp.showView("dossier_view.fxml");
        setActive(btnDossiers);
    }

    @FXML
    private void openFactures(ActionEvent event) {
        MainApp.showView("facture_view.fxml");
        setActive(btnFactures);
    }

    @FXML
    private void openHome(ActionEvent event) {
        MainApp.showView("home.fxml");
        setActive(btnAccueil);
    }

    // Mettre en surbrillance le bouton actif et retirer la classe des autres
    private void setActive(Button active) {
        Button[] all = new Button[]{btnAccueil, btnPatients, btnMedecins, btnRendezVous, btnDossiers, btnFactures};
        for (Button b : all) {
            if (b == null) continue;
            if (b == active) {
                if (!b.getStyleClass().contains("active")) b.getStyleClass().add("active");
            } else {
                b.getStyleClass().remove("active");
            }
        }
    }
}
