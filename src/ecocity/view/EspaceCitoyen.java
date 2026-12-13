package ecocity.view;

import ecocity.controller.ParkingController;
import ecocity.model.Utilisateur;
import ecocity.model.Zone;
import ecocity.service.Geolocalisation;
import ecocity.service.Geocodage;
import ecocity.service.RechercheZone;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.DateTimeException;
import java.util.ArrayList;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class EspaceCitoyen {

    private ParkingController controller;
    private Utilisateur citoyen;
    private NavigationZones navigation;

    private TextField adresse;
    private DatePicker date;
    private TextField heure;
    private ComboBox<Integer> duree;

    private VBox resultat;
    private VBox suggestions;
    private VBox contenu;

    private Button localisation;
    private Button rechercherAdresse;

    private double latitude;
    private double longitude;
    private boolean positionDisponible;

    public EspaceCitoyen(
            ParkingController controller,
            Utilisateur citoyen,
            NavigationZones navigation) {

        this.controller = controller;
        this.citoyen = citoyen;
        this.navigation = navigation;
    }

    // Interface principale du citoyen

    public void afficher() {

        contenu = new VBox(15);

        contenu.setPadding(new Insets(25));

        contenu.setAlignment(Pos.CENTER);

        Label titre = new Label("Win theb taparki ?");

        titre.getStyleClass().add("titre");

        Label bienvenue = new Label(
                "Marhbe " + citoyen.getNom());

        adresse = new TextField();

        adresse.setPromptText("Essem el rue ou quartier");

        date = new DatePicker(LocalDate.now());

        date.setMaxWidth(Double.MAX_VALUE);

        heure = new TextField(
                LocalTime.now()
                        .withSecond(0)
                        .withNano(0)
                        .toString());

        duree = new ComboBox<>();

        duree.getItems().addAll(
                30, 60, 90, 120, 180, 240);

        duree.setValue(60);

        duree.setMaxWidth(Double.MAX_VALUE);

        suggestions = new VBox(5);

        resultat = new VBox(10);

        positionDisponible = false;

        localisation = bouton("Ma position");

        localisation.setOnAction(
                e -> localiserAutomatiquement());

        rechercherAdresse = bouton(
                "Lawwej 3al adresse");

        rechercherAdresse.setOnAction(
                e -> chercherAdresses());

        Button verifier = bouton("Thabet el blassa");

        verifier.setOnAction(
                e -> verifierEmplacement());

        Button tickets = bouton("Mes tickets");

        tickets.getStyleClass().add("secondaire");

        tickets.setOnAction(
                e -> navigation.ouvrirTickets());

        Button quitter = bouton("Deconnexion");

        quitter.getStyleClass().add("secondaire");

        quitter.setOnAction(
                e -> navigation.deconnexion());

        contenu.getChildren().addAll(
                titre,
                bienvenue
        );

        VBox stationnement =
                navigation.stationnementActif();

        if (stationnement != null) {

            contenu.getChildren().add(stationnement);
        }

        VBox carte = carteQuartier();

        contenu.getChildren().addAll(
                carte,
                new Label("Win enti ?"),
                adresse,
                rechercherAdresse,
                suggestions,
                localisation,
                attribution(),
                new Label("Nhar"),
                date,
                new Label("Wa9t"),
                heure,
                new Label("Duree en minutes"),
                duree,
                verifier,
                resultat,
                tickets,
                quitter
        );

        adresse.textProperty().addListener(
                (obs, ancien, nouveau) -> {

                    positionDisponible = false;

                    resultat.getChildren().clear();

                    suggestions.getChildren().clear();
                });

        heure.textProperty().addListener(
                (obs, ancien, nouveau) -> {

                    resultat.getChildren().clear();

                    actualiserCarte(carte);
                });

        duree.setOnAction(e -> {

            resultat.getChildren().clear();

            actualiserCarte(carte);
        });

        date.setOnAction(e -> {

            resultat.getChildren().clear();

            actualiserCarte(carte);
        });

        afficherPage(contenu);
    }

    // Recherche manuelle des adresses

    private void chercherAdresses() {

        String texte = adresse.getText().trim();

        suggestions.getChildren().clear();

        if (texte.isEmpty()) {

            alerte("Adresse obligatoire");

            return;
        }

        ArrayList<String> locales = new ArrayList<>();

        for (Zone z : controller.getZones()) {

            if (z.getNom().toLowerCase()
                    .contains(texte.toLowerCase())) {

                locales.add(z.getNom());
            }
        }

        afficherSuggestions(locales);

        rechercherAdresse.setDisable(true);

        rechercherAdresse.setText("Recherche en cours...");

        VBox pageActuelle = contenu;

        Thread recherche = new Thread(() -> {

            ArrayList<String> adresses =
                    Geocodage.rechercherAdresses(texte);

            Platform.runLater(() -> {

                if (contenu != pageActuelle
                        || pageActuelle.getScene() == null) {

                    return;
                }

                rechercherAdresse.setDisable(false);

                rechercherAdresse.setText(
                        "Lawwej 3al adresse");

                if (!adresse.getText().trim()
                        .equals(texte)) {

                    return;
                }

                for (String a : adresses) {

                    if (!locales.contains(a)) {

                        locales.add(a);
                    }
                }

                afficherSuggestions(locales);
            });
        });

        recherche.setDaemon(true);

        recherche.start();
    }

    private void afficherSuggestions(
            ArrayList<String> adresses) {

        suggestions.getChildren().clear();

        for (String a : adresses) {

            Button choix = bouton(a);

            choix.setWrapText(true);

            choix.getStyleClass().add("secondaire");

            choix.setOnAction(e -> {

                adresse.setText(a);

                suggestions.getChildren().clear();
            });

            suggestions.getChildren().add(choix);
        }

        if (adresses.isEmpty()) {

            Label message = new Label(
                    "Aucune suggestion disponible.");

            message.setWrapText(true);

            suggestions.getChildren().add(message);
        }
    }

    // Localisation automatique

    private void localiserAutomatiquement() {

        localisation.setDisable(true);

        localisation.setText("Localisation en cours...");

        VBox pageActuelle = contenu;

        Geolocalisation.localiser(
                url -> navigation.ouvrirLien(url))

            .whenComplete((position, erreur) ->

                Platform.runLater(() -> {

                    if (contenu != pageActuelle
                            || pageActuelle.getScene() == null) {

                        return;
                    }

                    localisation.setDisable(false);

                    localisation.setText("Ma position");

                    if (erreur != null) {

                        alerte(
                                "Localisation indisponible. "
                                + "Da5el l'adresse.");

                        return;
                    }

                    confirmerAdresse(position);
                })
            );
    }

    // Confirmation de l'adresse

    private void confirmerAdresse(
            Geolocalisation.Position position) {

        String rue = position.adresse;

        if (rue.isBlank()
                && position.precision <= 50) {

            Zone z = RechercheZone.parCoordonnees(
                    controller.getZones(),
                    position.latitude,
                    position.longitude);

            if (z != null) {

                rue = z.getNom();
            }
        }

        if (position.precision > 500) {

            rue = "";
        }

        String rueDetectee = rue;

        TextInputDialog dialogue =
                new TextInputDialog(rueDetectee);

        dialogue.setTitle("Win Nparki ?");

        if (rueDetectee.isBlank()) {

            dialogue.setHeaderText(
                    "Ma najamnech nlawjou 3la blastek");

        } else if (position.precision > 50) {

            dialogue.setHeaderText(
                    "Adresse approximative. Confirme ou corrige.");

        } else {

            dialogue.setHeaderText(
                    "Hedhi hiya blastek ?");
        }

        dialogue.setContentText("Adresse :");

        dialogue.showAndWait().ifPresent(choix -> {

            if (choix.isBlank()) {

                alerte("Adresse obligatoire");

                return;
            }

            adresse.setText(choix.trim());

            resultat.getChildren().clear();

            positionDisponible = false;

            if (!rueDetectee.isBlank()
                    && position.precision <= 50
                    && choix.trim().equalsIgnoreCase(
                            rueDetectee)) {

                latitude = position.latitude;

                longitude = position.longitude;

                positionDisponible = true;
            }
        });
    }

    // Representation des zones

    private VBox carteQuartier() {

        VBox carte = new VBox(10);

        carte.setPadding(new Insets(10));

        carte.setStyle(
                "-fx-background-color: #252525;"
                + "-fx-background-radius: 12;");

        actualiserCarte(carte);

        return carte;
    }

    private void actualiserCarte(VBox carte) {

        carte.getChildren().clear();

        Label titre = new Label(
                "Plan des zones enregistrees");

        carte.getChildren().add(titre);

        for (Zone z : controller.getZones()) {

            Color couleur = Color.ORANGE;

            try {

                LocalDateTime arrivee =
                        date.getValue().atTime(
                                LocalTime.parse(
                                        heure.getText()));

                if (z.estAutorisee(
                        arrivee, duree.getValue())) {

                    couleur = Color.LIMEGREEN;

                } else {

                    couleur = Color.RED;
                }

            } catch (RuntimeException e) {

                couleur = Color.ORANGE;
            }

            Circle repere = new Circle(7, couleur);

            Button rue = bouton(z.getNom());

            rue.getStyleClass().add("secondaire");

            rue.setMaxWidth(Double.MAX_VALUE);

            rue.setOnAction(e -> {

                adresse.setText(z.getNom());

                resultat.getChildren().clear();
            });

            HBox ligne = new HBox(10);

            ligne.setAlignment(Pos.CENTER_LEFT);

            HBox.setHgrow(rue, Priority.ALWAYS);

            ligne.getChildren().addAll(
                    repere, rue);

            carte.getChildren().add(ligne);
        }

        Label legende = new Label(
                "Vert : autorise | Rouge : interdit");

        legende.setWrapText(true);

        Button maps = bouton("Voir Google Maps");

        maps.getStyleClass().add("secondaire");

        maps.setOnAction(e -> ouvrirCarte());

        carte.getChildren().addAll(
                legende, maps);
    }

    private void ouvrirCarte() {

        String recherche = adresse.getText().trim();

        if (recherche.isEmpty()) {

            recherche = "Tunis, Tunisie";

        } else {

            recherche += ", Tunisie";
        }

        String url =
                "https://www.google.com/maps/search/?api=1"
                + "&query="
                + URLEncoder.encode(
                        recherche,
                        StandardCharsets.UTF_8);

        navigation.ouvrirLien(url);
    }

    // Verification des restrictions

    private void verifierEmplacement() {

        resultat.getChildren().clear();

        try {

            if (adresse.getText().isBlank()) {

                throw new IllegalArgumentException(
                        "Adresse obligatoire");
            }

            if (date.getValue() == null) {

                throw new IllegalArgumentException(
                        "Date obligatoire");
            }

            LocalDateTime arrivee =
                    date.getValue().atTime(
                            LocalTime.parse(
                                    heure.getText().trim()));

            int minutes = duree.getValue();

            Zone zone = RechercheZone.parAdresse(
                    controller.getZones(),
                    adresse.getText());

            if (zone == null) {

                afficherZoneInconnue(
                        arrivee, minutes);

                return;
            }

            if (positionDisponible) {

                Zone proche =
                        RechercheZone.parCoordonnees(
                                controller.getZones(),
                                latitude,
                                longitude);

                if (proche != zone) {

                    alerte(
                            "Position et adresse incompatibles. "
                            + "Selectionner la rue manuellement.");

                    return;
                }
            }

            afficherResultat(
                    zone, arrivee, minutes);

        } catch (DateTimeException e) {

            alerte("Heure invalide : HH:mm");

        } catch (IllegalArgumentException e) {

            alerte(e.getMessage());
        }
    }

    private void afficherZoneInconnue(
            LocalDateTime arrivee, int minutes) {

        Label message = new Label(
                "Zone inconnue. "
                + "Risque de sabot non verifiable.");

        message.setWrapText(true);

        message.setStyle(
                "-fx-text-fill: #FBBF24;");

        resultat.getChildren().add(message);

        if (positionDisponible) {

            Button parkings = bouton(
                    "Parkinget a9reb lik");

            parkings.setOnAction(e ->

                    navigation.ouvrirParkings(
                            latitude,
                            longitude,
                            arrivee,
                            minutes));

            resultat.getChildren().add(parkings);
        }
    }

    private void afficherResultat(
            Zone zone,
            LocalDateTime arrivee,
            int minutes) {

        boolean autorisee =
                zone.estAutorisee(arrivee, minutes);

        Label nom = new Label(zone.getNom());

        Label statut = new Label();

        statut.setWrapText(true);

        resultat.getChildren().add(nom);

        if (autorisee) {

            statut.setText("Tnajem taparki !");

            statut.getStyleClass().add("succes");

            resultat.getChildren().add(statut);

        } else {

            statut.setText("Rod belek mel sabot !");

            statut.getStyleClass().add("erreur");

            Label motif = new Label(
                    "Motif : " + zone.getMotif());

            motif.setWrapText(true);

            Label horaires = new Label(
                    "Interdiction : "
                    + zone.getDebut()
                    + " - "
                    + zone.getFin());

            resultat.getChildren().addAll(
                    statut, motif, horaires);

            Button parkings = bouton(
                    "Parkinget a9reb lik");

            parkings.setOnAction(e ->

                    navigation.ouvrirParkings(
                            zone.getLatitude(),
                            zone.getLongitude(),
                            arrivee,
                            minutes));

            resultat.getChildren().add(parkings);
        }

        Label sortie = new Label(
                "Fin prevue : "
                + arrivee.plusMinutes(minutes));

        sortie.setWrapText(true);

        Label information = new Label(
                "Resultat selon les regles enregistrees. "
                + "Place libre sur voirie non garantie.");

        information.setWrapText(true);

        resultat.getChildren().addAll(
                sortie, information);
    }

    // Methodes utilitaires

    private HBox attribution() {

        Hyperlink locationiq =
                new Hyperlink("LocationIQ");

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
