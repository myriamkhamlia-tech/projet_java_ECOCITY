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
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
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
    private boolean selectionEnCours;

    private Zone zoneChoisie;
    private PauseTransition attenteRecherche;
    private Thread recherche;
    private int numeroRecherche;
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
        annulerRecherche();
        contenu = new VBox(15);
        contenu.setPadding(new Insets(22));
        contenu.setAlignment(Pos.TOP_CENTER);
        Label titre = new Label("Win theb tparki ?");
        titre.getStyleClass().add("titre");
        Label bienvenue = new Label(
                "Marhbe " + citoyen.getNom());
        adresse = new TextField();
        adresse.setPromptText("nom de la rue ou quartier");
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
        selectionEnCours = false;
        zoneChoisie = null;
        localisation = bouton("Ma position");
        localisation.setOnAction(
                e -> localiserAutomatiquement());
        rechercherAdresse = bouton(
                "rechercher l'adresse");
        rechercherAdresse.setOnAction(
                e -> chercherAdresses());
        Button verifier = bouton("confirmer l'adresse");
        verifier.setOnAction(
                e -> verifierEmplacement());
        Button tickets = bouton("Mes tickets");
        tickets.getStyleClass().add("secondaire");
        tickets.setOnAction(e -> {
            annulerRecherche();
            navigation.ouvrirTickets();
        });
        Button quitter = bouton("Deconnexion");
        quitter.getStyleClass().add("secondaire");
        quitter.setOnAction(e -> {
            annulerRecherche();
            navigation.deconnexion();
        });
        VBox entete = new VBox(5, bienvenue, titre);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setMaxWidth(Double.MAX_VALUE);
        contenu.getChildren().add(entete);
        VBox stationnement =
                navigation.stationnementActif();
        if (stationnement != null) {
            contenu.getChildren().add(stationnement);
        }
        VBox carte = carteQuartier();
        // Carte de recherche
        Label titreRecherche = new Label("Win enti ?");
        titreRecherche.getStyleClass().add("sous-titre");
        localisation.getStyleClass().add("secondaire");
        VBox rechercheAdresse = new VBox(10,
                titreRecherche, adresse, rechercherAdresse,
                suggestions, localisation, attribution());
        rechercheAdresse.getStyleClass().add("zone-card");
        rechercheAdresse.setMaxWidth(Double.MAX_VALUE);

        // Carte des conditions de stationnement
        Label titreConditions = new Label("Stationnement");
        titreConditions.getStyleClass().add("sous-titre");
        VBox conditions = new VBox(10,
                titreConditions,
                new Label("Nhar"), date,
                new Label("Wa9t"), heure,
                new Label("Duree en minutes"), duree,
                verifier);
        conditions.getStyleClass().add("zone-card");
        conditions.setMaxWidth(Double.MAX_VALUE);

        // Navigation existante
        HBox actions = new HBox(10, tickets, quitter);
        tickets.setMinWidth(0);
        quitter.setMinWidth(0);
        tickets.setMaxWidth(Double.MAX_VALUE);
        quitter.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tickets, Priority.ALWAYS);
        HBox.setHgrow(quitter, Priority.ALWAYS);

        contenu.getChildren().addAll(
                rechercheAdresse,
                conditions,
                carte,
                resultat,
                actions
        );
        // Recherche automatique
        attenteRecherche =
                new PauseTransition(Duration.millis(1200));
        attenteRecherche.setOnFinished(
                e -> chercherAdresses());
        adresse.textProperty().addListener(
                (obs, ancien, nouveau) -> {
            if (!selectionEnCours) {
                annulerRecherche();
                positionDisponible = false;
                zoneChoisie = null;
                resultat.getChildren().clear();
                suggestions.getChildren().clear();
                if (nouveau.trim().length() >= 3) {
                    afficherSuggestionsLocales(nouveau);
                    attenteRecherche.playFromStart();
                }
            }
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

    // Annulation de la recherche precedente

    private void annulerRecherche() {
        numeroRecherche++;
        if (attenteRecherche != null) {
            attenteRecherche.stop();
        }
        if (recherche != null) {
            recherche.interrupt();
            recherche = null;
        }
    }

    // Recherche dans les zones enregistrees

    private void afficherSuggestionsLocales(
            String texte) {
        suggestions.getChildren().clear();
        for (Zone z : controller.getZones()) {
            if (z.getNom().toLowerCase()
                    .contains(texte.toLowerCase())) {
                Button choix = bouton(z.getNom());
                choix.getStyleClass().add("secondaire");
                choix.setOnAction(e -> {
                    selectionnerAdresse(
                            z.getNom(),
                            z.getLatitude(),
                            z.getLongitude(),
                            z);
                });
                suggestions.getChildren().add(choix);
            }
        }
    }

    // Recherche des adresses avec LocationIQ

    private void chercherAdresses() {
        String texte = adresse.getText().trim();
        if (texte.length() < 3) {
            return;
        }
        annulerRecherche();
        int numero = numeroRecherche;
        afficherSuggestionsLocales(texte);
        Label chargement =
                new Label("Recherche en cours...");
        suggestions.getChildren().add(chargement);
        VBox pageActuelle = contenu;
        recherche = new Thread(() -> {
            ArrayList<Geocodage.Adresse> adresses =
                    Geocodage.rechercherPositions(texte);
            Platform.runLater(() -> {
                if (contenu != pageActuelle
                        || pageActuelle.getScene() == null
                        || numero != numeroRecherche) {
                    return;
                }
                suggestions.getChildren().remove(
                        chargement);
                afficherSuggestions(adresses);
            });
        });
        recherche.setDaemon(true);
        recherche.start();
    }

    // Affichage des suggestions LocationIQ

    private void afficherSuggestions(
            ArrayList<Geocodage.Adresse> adresses) {
        for (Geocodage.Adresse a : adresses) {
            Button choix = bouton(a.getNom());
            choix.setWrapText(true);
            choix.getStyleClass().add("secondaire");
            choix.setOnAction(e -> {
                selectionnerAdresse(
                        a.getNom(),
                        a.getLatitude(),
                        a.getLongitude(),
                        null);
            });
            suggestions.getChildren().add(choix);
        }
        if (suggestions.getChildren().isEmpty()) {
            Label message = new Label(
                    "Aucune suggestion disponible.");
            message.setWrapText(true);
            suggestions.getChildren().add(message);
        }
    }

    // Selection d'une adresse

    private void selectionnerAdresse(
            String nom,
            double lat,
            double lon,
            Zone zone) {
        annulerRecherche();
        selectionEnCours = true;
        adresse.setText(nom);
        selectionEnCours = false;
        latitude = lat;
        longitude = lon;
        positionDisponible = true;
        zoneChoisie = zone;
        suggestions.getChildren().clear();
        resultat.getChildren().clear();
    }

    // Localisation automatique

    private void localiserAutomatiquement() {
        annulerRecherche();
        int numero = numeroRecherche;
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
                    if (numero != numeroRecherche) {
                        return;
                    }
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
        if (rue == null || position.precision > 500) {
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
            if (!rueDetectee.isBlank()
                    && position.precision <= 50
                    && choix.trim().equalsIgnoreCase(
                            rueDetectee)) {
                selectionnerAdresse(
                        choix.trim(),
                        position.latitude,
                        position.longitude,
                        null);
            } else {
                adresse.setText(choix.trim());
                positionDisponible = false;
                zoneChoisie = null;
                resultat.getChildren().clear();
                chercherAdresses();
            }
        });
    }

    // Representation des zones

    private VBox carteQuartier() {
        VBox carte = new VBox(10);
        carte.setPadding(new Insets(10));
        carte.getStyleClass().add("map-drawing");
        actualiserCarte(carte);
        return carte;
    }

    private void actualiserCarte(VBox carte) {
        carte.getChildren().clear();
        Label titre = new Label(
                "Zones enregistrees");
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
                selectionnerAdresse(
                        z.getNom(),
                        z.getLatitude(),
                        z.getLongitude(),
                        z);
            });
            HBox ligne = new HBox(10);
            ligne.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(rue, Priority.ALWAYS);
            ligne.getChildren().addAll(
                    repere, rue);
            carte.getChildren().add(ligne);
        }
        Label legende = new Label(
                "Vert : autorise | Rouge : interdit"
                + " | Orange : inconnu");
        legende.setWrapText(true);
        carte.getChildren().add(legende);
    }

    // Recuperation du nom de la rue

    private String nomRue(String texte) {
        int position = texte.indexOf(",");
        if (position != -1) {
            texte = texte.substring(0, position);
        }
        return texte.trim();
    }

    // Recherche de la zone

    private Zone trouverZone() {
        if (zoneChoisie != null
                && controller.getZones().contains(zoneChoisie)) {
            return zoneChoisie;
        }
        String texte = adresse.getText().trim();
        Zone zone = null;
        Zone proche = null;
        if (positionDisponible) {
            proche = RechercheZone.parCoordonnees(
                    controller.getZones(),
                    latitude,
                    longitude);
        }
        for (Zone z : controller.getZones()) {
            boolean identique = z.getNom().trim()
                    .equalsIgnoreCase(texte);
            if (positionDisponible) {
                if (nomRue(z.getNom()).equalsIgnoreCase(
                        nomRue(texte))) {
                    identique = true;
                }
                if (proche != z) {
                    identique = false;
                }
            }
            if (identique) {
                if (zone != null) {
                    return null;
                }
                zone = z;
            }
        }
        return zone;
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
            if (duree.getValue() == null) {
                throw new IllegalArgumentException(
                        "Duree obligatoire");
            }
            LocalDateTime arrivee =
                    date.getValue().atTime(
                            LocalTime.parse(
                                    heure.getText().trim()));
            int minutes = duree.getValue();
            Zone zone = trouverZone();
            if (zone == null) {
                afficherZoneInconnue(
                        arrivee, minutes);
                return;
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
        message.getStyleClass().add("zone-inconnue");
        resultat.getChildren().add(message);
        if (positionDisponible) {
            Button parkings = bouton(
                    "Parkinget a9reb lik");
            parkings.setOnAction(e -> {
                annulerRecherche();
                navigation.ouvrirParkings(
                        latitude,
                        longitude,
                        arrivee,
                        minutes);
            });
            resultat.getChildren().add(parkings);
        } else {
            Label aide = new Label(
                    "Choisis une adresse dans les suggestions.");
            aide.setWrapText(true);
            resultat.getChildren().add(aide);
        }
    }

    private void afficherResultat(
            Zone zone,
            LocalDateTime arrivee,
            int minutes) {
        boolean autorisee =
                zone.estAutorisee(arrivee, minutes);
        Label nom = new Label(zone.getNom());
        nom.setWrapText(true);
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
            parkings.setOnAction(e -> {
                annulerRecherche();
                if (positionDisponible) {
                    navigation.ouvrirParkings(
                            latitude,
                            longitude,
                            arrivee,
                            minutes);
                } else {
                    navigation.ouvrirParkings(
                            zone.getLatitude(),
                            zone.getLongitude(),
                            arrivee,
                            minutes);
                }
            });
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

    private Button bouton(String texte) {
        Button b = new Button(texte);
        b.setPrefWidth(340);
        b.setMaxWidth(Double.MAX_VALUE);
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
        page.getStyleClass().add("zone-page");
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
