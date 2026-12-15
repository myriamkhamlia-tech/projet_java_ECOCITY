
package ecocity.view;

import ecocity.controller.ParkingController;
import ecocity.model.Utilisateur;
import ecocity.model.Zone;
import ecocity.service.Geocodage;

import java.time.LocalTime;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.Optional;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;

public class EspaceMunicipal {

    private ParkingController controller;
    private Utilisateur agent;
    private NavigationZones navigation;

    public EspaceMunicipal(
            ParkingController controller,
            Utilisateur agent,
            NavigationZones navigation) {

        this.controller = controller;
        this.agent = agent;
        this.navigation = navigation;
    }

    // Interface principale de la municipalite

    public void afficher() {

        if (agent == null
                || !"Baladiya".equals(agent.getRole())) {

            navigation.deconnexion();

            return;
        }

        VBox contenu = new VBox(15);

        contenu.setPadding(new Insets(25));

        contenu.setAlignment(Pos.CENTER);

        Label titre = new Label("Espace Baladiya");

        titre.getStyleClass().add("titre");

        Label bienvenue = new Label(
                "Marhbe " + agent.getNom());

        Label message = new Label(
                "Gestion des zones");

        message.getStyleClass().add("sous-titre");

        contenu.getChildren().addAll(
                titre,
                bienvenue,
                statistiques(),
                message
        );

        for (Zone z : controller.getZones()) {

            contenu.getChildren().add(
                    ficheZone(z));
        }

        if (controller.getZones().isEmpty()) {

            contenu.getChildren().add(
                    new Label("Aucune zone enregistree"));
        }

        Button ajouter = bouton("Zid zone");

        ajouter.setOnAction(
                e -> formulaire(null));

        Button quitter = bouton("Deconnexion");

        quitter.getStyleClass().add("secondaire");

        quitter.setOnAction(
                e -> navigation.deconnexion());

        contenu.getChildren().addAll(
                ajouter, quitter);

        afficherPage(contenu);
    }

    // Nombre de zones

    private HBox statistiques() {

        int autorisees = 0;
        int interdites = 0;

        for (Zone z : controller.getZones()) {

            if (z.isInterdit()) {

                interdites++;

            } else {

                autorisees++;
            }
        }

        VBox total = statistique(
                "Zones",
                controller.getZones().size(),
                "#FFFFFF");

        VBox vert = statistique(
                "Sans restriction",
                autorisees,
                "#BEF264");

        VBox rouge = statistique(
                "Avec restriction",
                interdites,
                "#FF7777");

        HBox ligne = new HBox(10);

        ligne.setAlignment(Pos.CENTER);

        ligne.getChildren().addAll(
                total, vert, rouge);

        return ligne;
    }

    private VBox statistique(
            String texte,
            int nombre,
            String couleur) {

        Label valeur = new Label(
                String.valueOf(nombre));

        valeur.setStyle(
                "-fx-font-size: 25px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + couleur + ";");

        Label titre = new Label(texte);

        titre.setWrapText(true);

        titre.setStyle("-fx-font-size: 11px;");

        VBox bloc = new VBox(5);

        bloc.setPadding(new Insets(10));

        bloc.setAlignment(Pos.CENTER);

        bloc.setPrefWidth(110);

        bloc.setStyle(
                "-fx-background-color: #252525;"
                + "-fx-background-radius: 10;");

        bloc.getChildren().addAll(
                valeur, titre);

        return bloc;
    }

    // Affichage d'une zone

    private VBox ficheZone(Zone z) {

        VBox fiche = new VBox(10);

        fiche.setPadding(new Insets(15));

        fiche.setStyle(
                "-fx-background-color: #252525;"
                + "-fx-background-radius: 12;");

        Label nom = new Label(z.getNom());

        nom.setWrapText(true);

        nom.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-font-size: 18px;");

        Label coordonnees = new Label(
                z.getLatitude()
                + ", "
                + z.getLongitude());

        Label statut = new Label();

        statut.setWrapText(true);

        if (z.isInterdit()) {

            statut.setText(
                    "Interdiction : "
                    + z.getDebut()
                    + " - "
                    + z.getFin());

            statut.getStyleClass().add("erreur");

        } else {

            statut.setText(
                    "Stationnement autorise");

            statut.getStyleClass().add("succes");
        }

        fiche.getChildren().addAll(
                nom, coordonnees, statut);

        if (z.isInterdit()) {

            Label motif = new Label(
                    "Motif : " + z.getMotif());

            motif.setWrapText(true);

            fiche.getChildren().add(motif);
        }

        Button modifier = bouton("Baddel el 9anoun");

        modifier.setOnAction(
                e -> formulaire(z));

        Button supprimer = bouton("Na77i zone");

        supprimer.getStyleClass().add("secondaire");

        supprimer.setOnAction(
                e -> supprimerZone(z));

        fiche.getChildren().addAll(
                modifier, supprimer);

        return fiche;
    }

    // Recherche d'une adresse avec LocationIQ

    private void chercherAdresse(
            TextField nom,
            TextField latitude,
            TextField longitude,
            VBox suggestions,
            Button chercher) {

        String texte = nom.getText().trim();

        suggestions.getChildren().clear();

        if (texte.length() < 3) {

            alerte("Da5el essem el rue");

            return;
        }

        chercher.setDisable(true);

        chercher.setText("Recherche en cours...");

        Thread recherche = new Thread(() -> {

            ArrayList<Geocodage.Adresse> adresses =
                    Geocodage.rechercherPositions(texte);

            Platform.runLater(() -> {

                if (suggestions.getScene() == null) {

                    return;
                }

                chercher.setDisable(false);

                chercher.setText("Lawwej 3al adresse");

                if (!nom.getText().trim().equals(texte)) {

                    return;
                }

                afficherSuggestions(
                        adresses,
                        nom,
                        latitude,
                        longitude,
                        suggestions);
            });
        });

        recherche.setDaemon(true);

        recherche.start();
    }

    // Affichage des adresses proposees

    private void afficherSuggestions(
            ArrayList<Geocodage.Adresse> adresses,
            TextField nom,
            TextField latitude,
            TextField longitude,
            VBox suggestions) {

        suggestions.getChildren().clear();

        for (Geocodage.Adresse a : adresses) {

            Button choix = bouton(a.getNom());

            choix.getStyleClass().add("secondaire");

            choix.setOnAction(e -> {

                nom.setText(a.getNom());

                latitude.setText(
                        String.valueOf(a.getLatitude()));

                longitude.setText(
                        String.valueOf(a.getLongitude()));

                suggestions.getChildren().clear();

                Label message = new Label(
                        "Adresse selectionnee");

                message.getStyleClass().add("succes");

                suggestions.getChildren().add(message);
            });

            suggestions.getChildren().add(choix);
        }

        if (adresses.isEmpty()) {

            Label message = new Label(
                    "Aucune adresse disponible. "
                    + "Da5el les coordonnees manuellement.");

            message.setWrapText(true);

            suggestions.getChildren().add(message);
        }
    }

    // Ajout ou modification d'une zone

    private void formulaire(Zone z) {

        Label titre = new Label();

        titre.getStyleClass().add("titre");

        TextField nom = new TextField();

        nom.setPromptText("Essem el rue");

        TextField latitude = new TextField();

        latitude.setPromptText("Latitude");

        TextField longitude = new TextField();

        longitude.setPromptText("Longitude");

        VBox suggestions = new VBox(5);

        CheckBox interdit =
                new CheckBox("Mamnou3 taparki");

        TextField debut = new TextField("08:00");

        TextField fin = new TextField("18:00");

        TextField motif = new TextField();

        motif.setPromptText(
                "Motif de l'interdiction");

        if (z == null) {

            titre.setText("Zid zone");

            nom.textProperty().addListener(
                    (obs, ancien, nouveau) -> {

                latitude.clear();

                longitude.clear();

                suggestions.getChildren().clear();
            });

        } else {

            titre.setText("Baddel el 9anoun");

            nom.setText(z.getNom());

            latitude.setText(
                    String.valueOf(z.getLatitude()));

            longitude.setText(
                    String.valueOf(z.getLongitude()));

            interdit.setSelected(z.isInterdit());

            if (z.getDebut() != null) {

                debut.setText(
                        z.getDebut().toString());
            }

            if (z.getFin() != null) {

                fin.setText(
                        z.getFin().toString());
            }

            motif.setText(
                    z.getMotif() == null
                    ? ""
                    : z.getMotif());

            nom.setDisable(true);

            latitude.setDisable(true);

            longitude.setDisable(true);
        }

        debut.setDisable(!interdit.isSelected());

        fin.setDisable(!interdit.isSelected());

        motif.setDisable(!interdit.isSelected());

        interdit.setOnAction(e -> {

            debut.setDisable(
                    !interdit.isSelected());

            fin.setDisable(
                    !interdit.isSelected());

            motif.setDisable(
                    !interdit.isSelected());
        });

        // Recherche avec LocationIQ

        Button chercher = bouton(
                "Lawwej 3al adresse");

        chercher.getStyleClass().add("secondaire");

        chercher.setOnAction(e ->

                chercherAdresse(
                        nom,
                        latitude,
                        longitude,
                        suggestions,
                        chercher));

        chercher.setVisible(z == null);

        chercher.setManaged(z == null);

        Label aide = new Label(
                "Choisis une adresse pour recuperer "
                + "automatiquement les coordonnees.");

        aide.setWrapText(true);

        aide.setVisible(z == null);

        aide.setManaged(z == null);

        // Enregistrement de la zone

        Button enregistrer = bouton("Enregistrer");

        enregistrer.setOnAction(e -> {

            try {

                LocalTime heureDebut = null;

                LocalTime heureFin = null;

                String raison = "";

                if (interdit.isSelected()) {

                    heureDebut = LocalTime.parse(
                            debut.getText().trim());

                    heureFin = LocalTime.parse(
                            fin.getText().trim());

                    raison = motif.getText().trim();

                    if (raison.isEmpty()) {

                        throw new IllegalArgumentException(
                                "Motif obligatoire");
                    }
                }

                if (z == null) {

                    if (nom.getText().isBlank()) {

                        throw new IllegalArgumentException(
                                "Nom obligatoire");
                    }

                    double lat = Double.parseDouble(
                            latitude.getText().trim());

                    double lon = Double.parseDouble(
                            longitude.getText().trim());

                    if (!Double.isFinite(lat)
                            || !Double.isFinite(lon)
                            || Math.abs(lat) > 90
                            || Math.abs(lon) > 180) {

                        throw new IllegalArgumentException(
                                "Coordonnees invalides");
                    }

                    Zone nouvelle = new Zone(
                            nom.getText().trim(),
                            lat,
                            lon,
                            interdit.isSelected(),
                            heureDebut,
                            heureFin,
                            raison);

                    controller.ajouterZone(
                            agent, nouvelle);

                } else {

                    controller.modifierZone(
                            agent,
                            z,
                            interdit.isSelected(),
                            heureDebut,
                            heureFin,
                            raison);
                }

                if (navigation.enregistrerDonnees()) {

                    afficher();

                } else {

                    alerte(
                            "Modification effectuee "
                            + "mais non sauvegardee.");

                    afficher();
                }

            } catch (NumberFormatException ex) {

                alerte("Coordonnees invalides");

            } catch (DateTimeException ex) {

                alerte("Horaire invalide : HH:mm");

            } catch (IllegalArgumentException ex) {

                alerte(ex.getMessage());

            } catch (SecurityException ex) {

                alerte("Acces non autorise");
            }
        });

        Button retour = bouton("Arja3");

        retour.getStyleClass().add("secondaire");

        retour.setOnAction(
                e -> afficher());

        HBox attribution = attribution();

        attribution.setVisible(z == null);

        attribution.setManaged(z == null);

        VBox contenu = new VBox(12);

        contenu.setAlignment(Pos.CENTER);

        contenu.setPadding(new Insets(25));

        contenu.getChildren().addAll(
                titre,
                new Label("Nom de la rue"),
                nom,
                chercher,
                suggestions,
                aide,
                attribution,
                new Label("Latitude"),
                latitude,
                new Label("Longitude"),
                longitude,
                interdit,
                new Label("Debut de l'interdiction"),
                debut,
                new Label("Fin de l'interdiction"),
                fin,
                new Label("Motif"),
                motif,
                enregistrer,
                retour
        );

        afficherPage(contenu);
    }

    // Suppression d'une zone

    private void supprimerZone(Zone z) {

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Win Nparki ?");

        confirmation.setHeaderText(
                "Supprimer cette zone ?");

        confirmation.setContentText(z.getNom());

        Optional<ButtonType> reponse =
                confirmation.showAndWait();

        if (reponse.isPresent()
                && reponse.get() == ButtonType.OK) {

            try {

                controller.supprimerZone(agent, z);

                if (!navigation.enregistrerDonnees()) {

                    alerte(
                            "Suppression effectuee "
                            + "mais non sauvegardee.");
                }

                afficher();

            } catch (IllegalArgumentException e) {

                alerte(e.getMessage());

            } catch (SecurityException e) {

                alerte("Acces non autorise");
            }
        }
    }

    // Attribution de LocationIQ

    private HBox attribution() {

        Hyperlink locationiq =
                new Hyperlink("Search by LocationIQ.com");

        Hyperlink osm =
                new Hyperlink("OpenStreetMap");

        locationiq.setOnAction(e ->

                navigation.ouvrirLien(
                        "https://locationiq.com/"));

        osm.setOnAction(e ->

                navigation.ouvrirLien(
                        "https://www.openstreetmap.org/copyright"));

        HBox ligne = new HBox(10);

        ligne.setAlignment(Pos.CENTER);

        ligne.getChildren().addAll(
                locationiq, osm);

        return ligne;
    }

    // Methodes utilitaires

    private Button bouton(String texte) {

        Button b = new Button(texte);

        b.setPrefWidth(340);

        b.setMinHeight(45);

        b.setWrapText(true);

        return b;
    }

    private void afficherPage(VBox contenu) {

        ScrollPane scroll = new ScrollPane(contenu);

        scroll.setFitToWidth(true);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        VBox page = new VBox(scroll);

        VBox.setVgrow(scroll, Priority.ALWAYS);

        page.getStylesheets().add(
                getClass().getResource("zones.css")
                        .toExternalForm());

        navigation.afficher(page);
    }

    private void alerte(String message) {

        Alert alerte =
                new Alert(Alert.AlertType.WARNING);

        alerte.setTitle("Win Nparki ?");

        alerte.setHeaderText(null);

        alerte.setContentText(message);

        alerte.showAndWait();
    }
}
