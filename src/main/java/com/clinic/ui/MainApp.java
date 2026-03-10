package com.clinic.ui;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(MainApp.class.getName());
    private static BorderPane rootLayout;
    private static Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        MainApp.primaryStage = primaryStage;
        primaryStage.setTitle("MedClinic - Gestion de clinique");

        // charger l'icône de l'application (logo) depuis resources/images/
        loadAppIcon(primaryStage);

        initRootLayout(primaryStage);

        // Charger la vue d'accueil par défaut
        showView("home.fxml");

        primaryStage.show();
    }

    /**
     * Essaie plusieurs noms de fichiers dans /images/ pour trouver une icône.
     */
    private void loadAppIcon(Stage primaryStage) {
        String[] candidates = new String[]{"/images/header.png", "/images/header.jpg", "/images/header.jpg.png", "/images/logo.png", "/images/icon.png"};
        boolean loaded = false;
        for (String path : candidates) {
            try (InputStream is = MainApp.class.getResourceAsStream(path)) {
                if (is != null) {
                    Image icon = new Image(is);
                    primaryStage.getIcons().add(icon);
                    LOGGER.info("Icône chargée depuis : " + path);
                    loaded = true;
                    break;
                }
            } catch (Exception e) {
                LOGGER.log(Level.FINE, "Tentative de chargement icône échouée pour : " + path, e);
            }
        }
        if (!loaded) {
            LOGGER.warning("Aucune icône trouvée dans /images/ — vérifie le dossier src/main/resources/images/ et le nom du fichier (ex: header.png)");
        }
    }

    /**
     * Initialise le BorderPane principal et l'associe au primaryStage.
     * Charge `dashboard.fxml` comme layout racine pour afficher le MenuBar.
     */
    private void initRootLayout(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/views/dashboard.fxml"));
            rootLayout = loader.load();
            Scene scene = new Scene(rootLayout, 900, 600);
            primaryStage.setScene(scene);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'initialisation du layout racine", e);
        }
    }

    /**
     * Charge une vue FXML dans la zone `content` (StackPane) du dashboard.
     * Applique un fondu d'apparition pour une transition plus douce.
     */
    public static void showView(String fxmlFile) {
        // vérifier ressource
        String resourcePath = "/views/" + fxmlFile;
        URL resUrl = MainApp.class.getResource(resourcePath);
        if (resUrl == null) {
            String msg = "Ressource introuvable: " + resourcePath;
            LOGGER.severe(msg);
            // avertir l'utilisateur sans casser la vue actuelle
            Platform.runLater(() -> {
                Alert a = new Alert(AlertType.ERROR);
                a.setTitle("Erreur");
                a.setHeaderText("Vue introuvable");
                a.setContentText(msg);
                a.showAndWait();
            });
            return;
        }

        try {
            // charger la vue (load() construit le graphe et initialise le controller)
            FXMLLoader loader = new FXMLLoader(resUrl);
            Parent view;
            try {
                view = loader.load();
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Erreur lors du chargement/initialisation du FXML: " + fxmlFile, ex);
                StringBuilder sb = new StringBuilder();
                java.io.StringWriter sw = new java.io.StringWriter();
                ex.printStackTrace(new java.io.PrintWriter(sw));
                sb.append(sw.toString());

                Platform.runLater(() -> {
                    Alert a = new Alert(AlertType.ERROR);
                    a.setTitle("Erreur");
                    a.setHeaderText("Impossible de charger/initialiser la vue: " + fxmlFile);
                    a.setContentText(ex.getMessage());

                    javafx.scene.control.TextArea ta = new javafx.scene.control.TextArea(sb.toString());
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

                    a.getDialogPane().setExpandableContent(expContent);
                    a.showAndWait();
                });
                return;
            }

            if (rootLayout == null) {
                LOGGER.severe("rootLayout est null, impossible de changer la vue");
                return;
            }

            // trouver le StackPane #content
            Node contentNode = rootLayout.lookup("#content");
            StackPane content;
            if (contentNode instanceof StackPane) {
                content = (StackPane) contentNode;
            } else if (rootLayout.getCenter() instanceof StackPane) {
                content = (StackPane) rootLayout.getCenter();
            } else {
                // wrap l'ancien centre
                Node oldCenter = rootLayout.getCenter();
                StackPane sp = new StackPane();
                if (oldCenter != null) sp.getChildren().add(oldCenter);
                rootLayout.setCenter(sp);
                content = sp;
            }

            // mettre à jour l'UI sur le thread FX
            StackPane finalContent = content;
            // log Etat avant remplacement
            LOGGER.info(() -> "Avant remplacement, enfants de #content = " + finalContent.getChildren().size() + " types: " + finalContent.getChildren().stream().map(n -> n.getClass().getSimpleName()).toList());

            Runnable doReplace = () -> {
                try {
                    // clear avant remplacement pour éviter superposition
                    finalContent.getChildren().clear();
                    finalContent.getChildren().add(view);

                    // log Etat après remplacement
                    LOGGER.info(() -> "Après remplacement, enfants de #content = " + finalContent.getChildren().size() + " types: " + finalContent.getChildren().stream().map(n -> n.getClass().getSimpleName()).toList());

                    // fade in
                    view.setOpacity(0);
                    FadeTransition ft = new FadeTransition(Duration.millis(250), view);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    ft.play();

                    // envoyer à l'arrière fenêtres non-primaires
                    for (Window w : Window.getWindows()) {
                        if (w != null && w.isShowing() && w != primaryStage) {
                            try {
                                if (w instanceof Stage) ((Stage) w).toBack();
                            } catch (Exception ignored) {}
                        }
                    }

                    if (primaryStage != null) primaryStage.toFront();

                    // focus
                    view.requestFocus();
                    Node focusTarget = view.lookup("#patientsCount");
                    if (focusTarget == null) {
                        focusTarget = view.lookup("#content");
                    }
                    if (focusTarget != null) focusTarget.requestFocus(); else finalContent.requestFocus();

                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Erreur lors de l'affichage de la vue: " + fxmlFile, e);
                    // construire un message avec stacktrace complet
                    StringBuilder sb = new StringBuilder();
                    java.io.StringWriter sw = new java.io.StringWriter();
                    e.printStackTrace(new java.io.PrintWriter(sw));
                    sb.append(sw.toString());

                    Alert a = new Alert(AlertType.ERROR);
                    a.setTitle("Erreur d'affichage");
                    a.setHeaderText("Impossible d'afficher la vue: " + fxmlFile);
                    a.setContentText(e.getMessage());

                    javafx.scene.control.TextArea ta = new javafx.scene.control.TextArea(sb.toString());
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

                    a.getDialogPane().setExpandableContent(expContent);
                    a.showAndWait();
                }
            };

            if (Platform.isFxApplicationThread()) {
                doReplace.run();
            } else {
                Platform.runLater(doReplace);
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur inattendue lors de la préparation de la vue: " + fxmlFile, e);
            StringBuilder sb = new StringBuilder();
            java.io.StringWriter sw = new java.io.StringWriter();
            e.printStackTrace(new java.io.PrintWriter(sw));
            sb.append(sw.toString());
            Platform.runLater(() -> {
                Alert a = new Alert(AlertType.ERROR);
                a.setTitle("Erreur");
                a.setHeaderText("Erreur interne lors du chargement de la vue");
                a.setContentText(e.getMessage());

                javafx.scene.control.TextArea ta = new javafx.scene.control.TextArea(sb.toString());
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

                a.getDialogPane().setExpandableContent(expContent);
                a.showAndWait();
            });
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
