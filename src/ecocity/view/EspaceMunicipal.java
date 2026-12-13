package ecocity.view;

import ecocity.controller.ParkingController;
import ecocity.model.Utilisateur;
import ecocity.model.Zone;

import java.time.LocalTime;
import java.time.DateTimeException;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Optional;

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
                || !agent.getRole().equals("Baladiya")) {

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

        HBox ligne = new HBox(8);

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

        CheckBox interdit =
                new CheckBox("Mamnou3 taparki");

        TextField debut = new TextField("08:00");

        TextField fin = new TextField("18:00");

        TextField motif = new TextField();

        motif.setPromptText(
                "Motif de l'interdiction");

        if (z == null) {

            titre.setText("Zid zone");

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

        Button carte = bouton(
                "Choisir sur Google Maps");

        carte.getStyleClass().add("secondaire");

        carte.setOnAction(e ->

                navigation.ouvrirLien(
                        "https://www.google.com/maps/"));

        carte.setDisable(z != null);

        Label aide = new Label(
                "Copier les coordonnees depuis Google Maps.");

        aide.setWrapText(true);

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

        VBox contenu = new VBox(12);

        contenu.setAlignment(Pos.CENTER);

        contenu.setPadding(new Insets(25));

        contenu.getChildren().addAll(
                titre,
                new Label("Nom de la rue"),
                nom,
                carte,
                aide,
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