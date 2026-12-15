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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.time.format.DateTimeFormatter;


// affiche l'espace citoyen pour chercher une adresse et vérifier les règles de stationnement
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
    // garde les coordonnées choisies et la zone enregistrée quand elle existe
    private double latitude;
    private double longitude;
    private boolean positionDisponible;
    private boolean selectionEnCours;
    private Zone zoneChoisie;

    // reçoit le compte connecté, le contrôleur et l'accès aux autres écrans
    public EspaceCitoyen(ParkingController controller,Utilisateur citoyen,NavigationZones navigation) {
        this.controller = controller;
        this.citoyen = citoyen;
        this.navigation = navigation;
    }

    // prépare le formulaire et les boutons qui permettent de vérifier un emplacement
    public void afficher() {
    	contenu = new VBox(10);
    	contenu.getStyleClass().add("citoyen-contenu");
        contenu.setPadding(new Insets(16));
        contenu.setAlignment(Pos.TOP_CENTER);
        Label titre = new Label("Win Nparki ?");
        titre.getStyleClass().add("titre");
        Label bienvenue = new Label("Marhbe " + citoyen.getNom());

        bienvenue.setGraphic(icone("bonjour.png", 18));

        bienvenue.setContentDisplay(ContentDisplay.RIGHT);

        bienvenue.setGraphicTextGap(5);        adresse = new TextField();
        adresse.setPromptText("nom de la rue ou quartier");
        // propose la date et l'heure actuelles avec une durée de 60 minutes par défaut
        date = new DatePicker(LocalDate.now());
        date.setMaxWidth(Double.MAX_VALUE);
        heure = new TextField(LocalTime.now().withSecond(0).withNano(0).toString());
        duree = new ComboBox<>();
        duree.getItems().addAll(30, 60, 90, 120, 180, 240);
        duree.setValue(60);
        duree.setMaxWidth(Double.MAX_VALUE);
        // remet à zéro la sélection et les résultats à chaque ouverture de l'écran
        suggestions = new VBox(5);
        resultat = new VBox(10);
        positionDisponible = false;
        selectionEnCours = false;
        zoneChoisie = null;
        localisation = bouton("Ma position");
        localisation.setGraphic(icone("citoyen-position.png", 20));
        localisation.setOnAction(e -> localiserAutomatiquement());
        rechercherAdresse = bouton("rechercher l'adresse");

        rechercherAdresse.setGraphic(
                icone("citoyen-recherche.png", 20));
        rechercherAdresse.setOnAction(e -> chercherAdresses());
        Button verifier = bouton("confirmer l'adresse");
        verifier.setOnAction(e -> verifierEmplacement());
        Button tickets = bouton("Mes tickets");

        tickets.setGraphic(
                icone("citoyen-ticket.png", 20));
        tickets.getStyleClass().add("secondaire");
        tickets.setOnAction(e -> {
            navigation.ouvrirTickets();
        });
        Button quitter = bouton("Deconnexion");

        quitter.setGraphic(
                icone("citoyen-quitter.png", 20));
        quitter.getStyleClass().add("secondaire");
        quitter.setOnAction(e -> {
            navigation.deconnexion();
        });
        VBox entete = new VBox(5, bienvenue, titre);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setMaxWidth(Double.MAX_VALUE);
     // regroupe le titre et le logo

        HBox haut = new HBox(10,
                entete, icone("location.png", 42));

        haut.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(entete, Priority.ALWAYS);

        contenu.getChildren().add(haut);        // ajoute le panneau du stationnement en cours quand il est disponible
        VBox stationnement = navigation.stationnementActif();
        if (stationnement != null) {
            contenu.getChildren().add(stationnement);
        }
        VBox carte = carteQuartier();
        // réunit la saisie manuelle, les suggestions et le bouton de localisation
        Label titreRecherche = new Label("Win enti ?");
        titreRecherche.getStyleClass().add("sous-titre");
        localisation.getStyleClass().add("secondaire");
        VBox rechercheAdresse = new VBox(7,
                titreRecherche, adresse, rechercherAdresse,
                suggestions, localisation, attribution());
        rechercheAdresse.getStyleClass().add("zone-card");
        rechercheAdresse.setMaxWidth(Double.MAX_VALUE);
        // réunit la date, l'heure et la durée du stationnement à vérifier
        Label titreConditions = new Label("Stationnement");
        titreConditions.getStyleClass().add("sous-titre");

	     // regroupe l'heure et la durée sur la même ligne
	
        // ajoute les icones aux informations de stationnement

        Label labelDate = new Label("Nhar");
        labelDate.setGraphic(icone("citoyen-calendrier.png", 17));
        Label labelHeure = new Label("Wa9t");
        labelHeure.setGraphic(icone("citoyen-heure.png", 17));

        Label labelDuree = new Label("Duree en minutes");
        labelDuree.setGraphic(icone("citoyen-duree.png", 17));

        VBox blocHeure = new VBox(5, labelHeure, heure);

        VBox blocDuree = new VBox(5, labelDuree, duree);
	
	     blocHeure.setMaxWidth(Double.MAX_VALUE);
	     blocDuree.setMaxWidth(Double.MAX_VALUE);
	
	     heure.setMaxWidth(Double.MAX_VALUE);
	     duree.setMaxWidth(Double.MAX_VALUE);
	
	     HBox ligneHoraire = new HBox(10,
	             blocHeure, blocDuree);
	
	     HBox.setHgrow(blocHeure, Priority.ALWAYS);
	     HBox.setHgrow(blocDuree, Priority.ALWAYS);
	
	
	     // regroupe les informations du stationnement
	
	     VBox conditions = new VBox(7,
	    	        titreConditions,
	    	        labelDate,
	    	        date,
	    	        ligneHoraire,
	    	        verifier);

        conditions.getStyleClass().add("zone-card");
        conditions.setMaxWidth(Double.MAX_VALUE);
        // partage la largeur disponible entre les boutons de tickets et de déconnexion
        HBox actions = new HBox(10, tickets, quitter);
        tickets.setContentDisplay(ContentDisplay.TOP);
        quitter.setContentDisplay(ContentDisplay.TOP);

        tickets.getStyleClass().add("navigation-bouton");
        quitter.getStyleClass().add("navigation-bouton");
        tickets.setMinWidth(0);
        quitter.setMinWidth(0);
        tickets.setMaxWidth(Double.MAX_VALUE);
        quitter.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tickets, Priority.ALWAYS);
        HBox.setHgrow(quitter, Priority.ALWAYS);
        contenu.getChildren().addAll(
                rechercheAdresse,
                conditions,
                resultat,
                carte,
                actions
        );
        // efface les anciennes coordonnées si le citoyen change l'adresse
        adresse.textProperty().addListener((obs, ancien, nouveau) -> {
            if (!selectionEnCours) {
                positionDisponible = false;
                zoneChoisie = null;
                resultat.getChildren().clear();
                suggestions.getChildren().clear();
            }
        });
        // actualise les couleurs et efface l'ancien résultat quand le créneau change
        heure.textProperty().addListener((obs, ancien, nouveau) -> {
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

    // propose les zones enregistrées dont le nom contient le texte saisi
    private void afficherSuggestionsLocales(String texte) {
        suggestions.getChildren().clear();
        for (Zone z : controller.getZones()) {
            if (z.getNom().toLowerCase().contains(texte.toLowerCase())) {
                Button choix = bouton(z.getNom());
                choix.getStyleClass().add("secondaire");
                // une suggestion locale fournit la zone exacte avec ses coordonnées
                choix.setOnAction(e -> {
                    selectionnerAdresse(z.getNom(), z.getLatitude(), z.getLongitude(), z);
                });
                suggestions.getChildren().add(choix);
            }
        }
    }

    // recherche les adresses uniquement lorsque le citoyen le demande
    private void chercherAdresses() {
        String texte = adresse.getText().trim();
        if (texte.length() < 3) {
            alerte("Saisis au moins trois caracteres.");
            return;
        }
        afficherSuggestionsLocales(texte);

        ArrayList<Geocodage.Adresse> adresses =
                Geocodage.rechercherPositions(texte);

        afficherSuggestions(adresses);
    }

    // ajoute les résultats de LocationIQ aux suggestions locales déjà affichées
    private void afficherSuggestions(ArrayList<Geocodage.Adresse> adresses) {
        for (Geocodage.Adresse a : adresses) {
            Button choix = bouton(a.getNom());
            choix.setWrapText(true);
            choix.getStyleClass().add("secondaire");
            choix.setOnAction(e -> {
                selectionnerAdresse(a.getNom(), a.getLatitude(), a.getLongitude(), null);
            });
            suggestions.getChildren().add(choix);
        }
        if (suggestions.getChildren().isEmpty()) {
            Label message = new Label("Aucune suggestion disponible.");
            message.setWrapText(true);
            suggestions.getChildren().add(message);
        }
    }

    // mémorise l'adresse choisie, ses coordonnées et la zone associée si elle existe
    private void selectionnerAdresse(String nom, double lat, double lon, Zone zone) {
        // évite de réinitialiser la sélection pendant la copie du nom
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

    // demande la position puis propose au citoyen de confirmer l'adresse détectée
    private void localiserAutomatiquement() {
        contenu.setDisable(true);
        localisation.setText("Localisation en cours...");
        VBox pageActuelle = contenu;
        Geolocalisation.localiser(url -> navigation.ouvrirLien(url))
                .whenComplete((position, erreur) -> Platform.runLater(() -> {
                    if (contenu != pageActuelle || pageActuelle.getScene() == null
                            || pageActuelle.getScene().getWindow() == null) {
                        return;
                    }
                    // réactive le formulaire après la réponse du navigateur
                    contenu.setDisable(false);
                    localisation.setText("Ma position");
                    if (erreur != null) {
                        alerte("Localisation indisponible. " + "Da5el l'adresse.");
                        return;
                    }
                    confirmerAdresse(position);
                }));
    }

    // laisse le citoyen confirmer ou corriger l'adresse proposée par la localisation
    private void confirmerAdresse(Geolocalisation.Position position) {
        String rue = position.adresse;
        // propose un champ vide si l'adresse est absente ou si la position est trop imprécise
        if (rue == null || position.precision > 500) {
            rue = "";
        }
        String rueDetectee = rue;
        TextInputDialog dialogue = new TextInputDialog(rueDetectee);
        dialogue.setTitle("Win Nparki ?");
        if (rueDetectee.trim().isEmpty()) {
            dialogue.setHeaderText("Ma najamnech nlawjou 3la blastek");
        } else if (position.precision > 50) {
            dialogue.setHeaderText("Adresse approximative. Confirme ou corrige.");
        } else {
            dialogue.setHeaderText("Hedhi hiya blastek ?");
        }
        dialogue.setContentText("Adresse :");
        dialogue.showAndWait().ifPresent(choix -> {
            if (choix.trim().isEmpty()) {
                alerte("Adresse obligatoire");
                return;
            }
            // garde la position détectée si elle est assez précise et que le citoyen confirme l'adresse
            if (!rueDetectee.trim().isEmpty()
                    && position.precision <= 50
                    && choix.trim().equalsIgnoreCase(rueDetectee)) {
                selectionnerAdresse(choix.trim(), position.latitude, position.longitude, null);
            } else {
                // recherche les coordonnées correspondant à l'adresse saisie
                adresse.setText(choix.trim());
                positionDisponible = false;
                zoneChoisie = null;
                resultat.getChildren().clear();
                chercherAdresses();
            }
        });
    }

    // crée le panneau qui présente les zones enregistrées avec des repères colorés
    private VBox carteQuartier() {
        VBox carte = new VBox(10);
        carte.setPadding(new Insets(10));
        carte.getStyleClass().add("map-drawing");
        actualiserCarte(carte);
        return carte;
    }

    // recalcule la couleur de chaque zone pour le créneau renseigné
    private void actualiserCarte(VBox carte) {
        carte.getChildren().clear();
        Label titre = new Label("Zones enregistrees");
        carte.getChildren().add(titre);
        for (Zone z : controller.getZones()) {
            Color couleur = Color.ORANGE;
            try {
                LocalDateTime arrivee = date.getValue().atTime(LocalTime.parse(heure.getText()));
                if (z.estAutorisee(arrivee, duree.getValue())) {
                    couleur = Color.LIMEGREEN;
                } else {
                    couleur = Color.RED;
                }
            } catch (RuntimeException e) {
                // garde l'orange si une erreur empêche de vérifier le créneau
                couleur = Color.ORANGE;
            }
            Circle repere = new Circle(7, couleur);
            Button rue = bouton(z.getNom());
            rue.getStyleClass().add("secondaire");
            rue.setMaxWidth(Double.MAX_VALUE);
            rue.setOnAction(e -> {
                selectionnerAdresse(z.getNom(), z.getLatitude(), z.getLongitude(), z);
            });
            HBox ligne = new HBox(10);
            ligne.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(rue, Priority.ALWAYS);
            ligne.getChildren().addAll(repere, rue);
            carte.getChildren().add(ligne);
        }
        Label legende = new Label(
                "Vert : autorise | Rouge : interdit"
                        + " | Orange : inconnu");
        legende.setWrapText(true);
        carte.getChildren().add(legende);
    }

    // garde la partie avant la première virgule pour comparer les noms de rues
    private String nomRue(String texte) {
        int position = texte.indexOf(",");
        if (position != -1) {
            texte = texte.substring(0, position);
        }
        return texte.trim();
    }

    // retrouve la zone choisie ou cherche une correspondance avec l'adresse saisie
    private Zone trouverZone() {
        if (zoneChoisie != null && controller.getZones().contains(zoneChoisie)) {
            return zoneChoisie;
        }
        String texte = adresse.getText().trim();
        Zone zone = null;
        Zone proche = null;
        if (positionDisponible) {
            proche = RechercheZone.parCoordonnees(controller.getZones(), latitude, longitude);
        }
        for (Zone z : controller.getZones()) {
            boolean identique = z.getNom().trim().equalsIgnoreCase(texte);
            if (positionDisponible) {
                // avec des coordonnées, le nom de rue peut suffire si la zone est proche
                if (nomRue(z.getNom()).equalsIgnoreCase(nomRue(texte))) {
                    identique = true;
                }
                if (proche != z) {
                    identique = false;
                }
            }
            if (identique) {
                // renvoie null si plusieurs zones correspondent à la même adresse
                if (zone != null) {
                    return null;
                }
                zone = z;
            }
        }
        return zone;
    }

    // vérifie la saisie et utilise le créneau demandé pour afficher le résultat
    private void verifierEmplacement() {
        resultat.getChildren().clear();
        try {
            if (adresse.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Adresse obligatoire");
            }
            if (date.getValue() == null) {
                throw new IllegalArgumentException("Date obligatoire");
            }
            if (duree.getValue() == null) {
                throw new IllegalArgumentException("Duree obligatoire");
            }
            // combine la date et l'heure saisies pour former l'heure d'arrivée
            LocalDateTime arrivee = date.getValue().atTime(LocalTime.parse(heure.getText().trim()));
            int minutes = duree.getValue();
            Zone zone = trouverZone();
            if (zone == null) {
                afficherZoneInconnue(arrivee, minutes);
                return;
            }
            afficherResultat(zone, arrivee, minutes);
        } catch (DateTimeException e) {
            alerte("Heure invalide : HH:mm");
        } catch (IllegalArgumentException e) {
            alerte(e.getMessage());
        }
    }

    // explique que le risque de sabot est inconnu quand la zone reste indéterminée
    private void afficherZoneInconnue(LocalDateTime arrivee, int minutes) {
        Label message = new Label(
                "Zone inconnue. "
                        + "Risque de sabot non verifiable.");
        message.setWrapText(true);
        message.getStyleClass().add("zone-inconnue");
        resultat.getChildren().add(message);
        // propose les parkings proches si les coordonnées sont disponibles
        if (positionDisponible) {
            Button parkings = bouton("Parkinget a9reb lik");
            parkings.setOnAction(e -> {
                navigation.ouvrirParkings(latitude, longitude, arrivee, minutes);
            });
            resultat.getChildren().add(parkings);
        } else {
            Label aide = new Label("Choisis une adresse dans les suggestions.");
            aide.setWrapText(true);
            resultat.getChildren().add(aide);
        }
    }

    // affiche le statut du stationnement pour la durée demandée dans la zone trouvée
    private void afficherResultat(Zone zone, LocalDateTime arrivee, int minutes) {
        boolean autorisee = zone.estAutorisee(arrivee, minutes);
        Label nom = new Label(zone.getNom());
        nom.getStyleClass().add("sous-titre");
        nom.setWrapText(true);

        Label statut = new Label();
        statut.setWrapText(true);
        statut.setMaxWidth(Double.MAX_VALUE);
        resultat.getChildren().add(nom);
        if (autorisee) {
        	statut.setText("✓  Tnajem tparki !");            statut.getStyleClass().add("succes");
            resultat.getChildren().add(statut);
        } else {
            // donne le motif et les horaires de l'interdiction
            statut.setText("⚠  Rod belek mel sabot !");
            statut.getStyleClass().add("erreur");
            Label motif = new Label("Motif : " + zone.getMotif());
            motif.setWrapText(true);
            Label horaires = new Label(
                    "Interdiction : "
                            + zone.getDebut()
                            + " - "
                            + zone.getFin());
            resultat.getChildren().addAll(statut, motif, horaires);
            Button parkings = bouton("Parkinget a9reb lik");
            parkings.setOnAction(e -> {
                // utilise la position choisie ou les coordonnées de la zone comme point de départ
                if (positionDisponible) {
                    navigation.ouvrirParkings(latitude, longitude, arrivee, minutes);
                } else {
                    navigation.ouvrirParkings(
                            zone.getLatitude(), zone.getLongitude(), arrivee, minutes);
                }
            });
            resultat.getChildren().add(parkings);
        }
        // calcule l'heure de départ prévue en ajoutant la durée à l'heure d'arrivée
        Label sortie = new Label("Fin prevue : "
                + arrivee.plusMinutes(minutes).format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm")));      
             sortie.setWrapText(true);
        Label information = new Label(
                "Resultat selon les regles enregistrees. "
                        + "Place libre sur voirie non garantie.");
        information.setWrapText(true);
        resultat.getChildren().addAll(sortie, information);
    }

    // affiche les liens vers LocationIQ et OpenStreetMap sous la recherche
    private HBox attribution() {
        Hyperlink locationiq = new Hyperlink("Search by LocationIQ.com");
        Hyperlink osm = new Hyperlink("OpenStreetMap");
        locationiq.setOnAction(e -> navigation.ouvrirLien("https://locationiq.com/"));
        osm.setOnAction(e -> navigation.ouvrirLien("https://www.openstreetmap.org/copyright"));
        HBox ligne = new HBox(10);
        ligne.setAlignment(Pos.CENTER);
        ligne.getChildren().addAll(locationiq, osm);
        return ligne;
    }
    

	 // charge une icone et adapte sa taille
	
	 private ImageView icone(String nom, int taille) {
	
	     Image image = new Image(
	             getClass().getResourceAsStream("images/" + nom));
	
	     ImageView vue = new ImageView(image);
	
	     vue.setFitWidth(taille);
	     vue.setFitHeight(taille);
	     vue.setPreserveRatio(true);
	
	     return vue;
	 }


    // donne aux boutons une taille commune et permet au texte long de passer à la ligne
    private Button bouton(String texte) {
        Button b = new Button(texte);
        b.setPrefWidth(340);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinHeight(45);
        b.setWrapText(true);
        return b;
    }

    // rend la page défilable et applique la feuille de style des zones
    private void afficherPage(VBox contenu) {
        ScrollPane scroll = new ScrollPane(contenu);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox page = new VBox(scroll);
        page.getStyleClass().add("zone-page");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        page.getStylesheets().add(getClass().getResource("zones.css").toExternalForm());
        navigation.afficher(page);
    }

    // affiche un avertissement et attend que l'utilisateur ferme la fenêtre
    private void alerte(String message) {
        Alert alerte = new Alert(Alert.AlertType.WARNING);
        alerte.setTitle("Win Nparki ?");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}
