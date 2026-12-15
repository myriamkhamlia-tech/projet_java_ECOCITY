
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.net.URL;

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

    // affiche l'interface principale de l'agent municipal
    public void afficher() {

        // verifie que l'utilisateur possede le role municipal
        if (agent == null
                || !"Baladiya".equals(agent.getRole())) {

            navigation.deconnexion();
            return;
        }

        VBox contenu = new VBox(12);
        contenu.setPadding(new Insets(16));
        contenu.setAlignment(Pos.TOP_CENTER);

        // affiche le message de bienvenue avec son icone
        Label bienvenue = new Label("Marhbe " + agent.getNom());
        bienvenue.getStyleClass().add("municipal-bienvenue");
        bienvenue.setGraphic(icone("bonjour.png", 18));
        bienvenue.setContentDisplay(ContentDisplay.RIGHT);

        Label titre = new Label("Espace municipal");
        titre.getStyleClass().add("titre");

        // regroupe le titre et le logo de l'application
        VBox textes = new VBox(5, bienvenue, titre);
        HBox.setHgrow(textes, Priority.ALWAYS);

        HBox entete = new HBox(10,
                textes, icone("location.png", 45));

        entete.setAlignment(Pos.CENTER_LEFT);

        // permet d'ouvrir le formulaire d'ajout d'une zone
        Button ajouter = bouton("+ Ajouter une zone");
        ajouter.setOnAction(e -> formulaire(null));

        Label message = new Label("Zones enregistrées");
        message.getStyleClass().add("sous-titre");
        message.setMaxWidth(Double.MAX_VALUE);

        contenu.getChildren().addAll(
                entete,
                statistiques(),
                ajouter,
                message);

        // affiche une fiche pour chaque zone enregistree
        for (Zone z : controller.getZones()) {

            contenu.getChildren().add(ficheZone(z));
        }

        // affiche un message si aucune zone n'est disponible
        if (controller.getZones().isEmpty()) {

            contenu.getChildren().add(
                    new Label("Aucune zone enregistrée"));
        }

        // permet a l'agent municipal de fermer sa session
        Button quitter = bouton("Déconnexion");
        quitter.getStyleClass().add("secondaire");
        quitter.setGraphic(icone("citoyen-quitter.png", 20));
        quitter.setGraphicTextGap(8);
        quitter.setOnAction(e -> navigation.deconnexion());

        contenu.getChildren().add(quitter);

        afficherPage(contenu);
    }

    // calcule le nombre de zones avec et sans restriction
    private HBox statistiques() {

        int autorisees = 0;
        int interdites = 0;

        // compte les zones selon leur type de reglementation
        for (Zone z : controller.getZones()) {

            if (z.isInterdit()) {
                interdites++;
            } else {
                autorisees++;
            }
        }

        // construit les trois cartes de statistiques
        VBox total = statistique(
                "Zones",
                controller.getZones().size(),
                "municipal-total");

        VBox vert = statistique(
                "Sans restriction",
                autorisees,
                "municipal-autorise");

        VBox rouge = statistique(
                "Avec restriction",
                interdites,
                "municipal-interdit");

        HBox ligne = new HBox(8, total, vert, rouge);
        ligne.setAlignment(Pos.CENTER);

        return ligne;
    }


    // construit une carte contenant une statistique
    private VBox statistique(
            String texte,
            int nombre,
            String couleur) {

        Label valeur = new Label(String.valueOf(nombre));
        valeur.getStyleClass().add("municipal-valeur");

        Label titre = new Label(texte);
        titre.setWrapText(true);
        titre.setAlignment(Pos.CENTER);
        titre.setStyle("-fx-font-size: 11px;");
        titre.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // regroupe la valeur et son titre dans une carte
        VBox bloc = new VBox(5, valeur, titre);
        bloc.setAlignment(Pos.CENTER);

        bloc.setPrefWidth(110);
        bloc.setMinWidth(0);
        bloc.setMaxWidth(Double.MAX_VALUE);

        bloc.getStyleClass().addAll(
                "municipal-statistique", couleur);

        // permet aux trois cartes d'occuper la meme largeur
        HBox.setHgrow(bloc, Priority.ALWAYS);

        return bloc;
    }

    // construit une fiche contenant les informations d'une zone
    private VBox ficheZone(Zone z) {

        VBox fiche = new VBox(9);
        fiche.getStyleClass().add("municipal-carte");
        fiche.setMaxWidth(Double.MAX_VALUE);

        // affiche le nom de la zone avec une icone de localisation
        Label nom = new Label(z.getNom());
        nom.setWrapText(true);
        nom.getStyleClass().add("municipal-nom");
        nom.setGraphic(icone("citoyen-position.png", 20));
        nom.setGraphicTextGap(8);

        // affiche les coordonnees geographiques de la zone
        Label coordonnees = new Label(
                String.format(java.util.Locale.US, "%.5f, %.5f",
                        z.getLatitude(), z.getLongitude()));

        coordonnees.getStyleClass().add("municipal-bienvenue");

        Label statut = new Label();
        statut.setWrapText(true);
        statut.setMaxWidth(Double.MAX_VALUE);

        statut.getStyleClass().add("municipal-statut");

        // affiche la reglementation appliquee dans la zone
        if (z.isInterdit()) {

            statut.setText("Interdiction : "
                    + z.getDebut() + " - " + z.getFin());

            statut.getStyleClass().add("municipal-interdit");
            statut.setGraphic(icone("citoyen-heure.png", 17));

        } else {

            statut.setText("Stationnement autorisé");
            statut.getStyleClass().add("municipal-autorise");
        }

        fiche.getChildren().addAll(
                nom, coordonnees, statut);

        // affiche le motif uniquement pour les zones avec restriction
        if (z.isInterdit()) {

            Label motif = new Label("Motif : " + z.getMotif());
            motif.setWrapText(true);

            fiche.getChildren().add(motif);
        }

        // permet de modifier les regles de stationnement
        Button modifier = bouton("Modifier");
        modifier.getStyleClass().add("municipal-modifier");
        modifier.setOnAction(e -> formulaire(z));

        // permet de supprimer la zone apres confirmation
        Button supprimer = bouton("Supprimer");
        supprimer.getStyleClass().add("municipal-supprimer");
        supprimer.setOnAction(e -> supprimerZone(z));

        modifier.setPrefWidth(150);
        supprimer.setPrefWidth(150);

        modifier.setMinWidth(0);
        supprimer.setMinWidth(0);

        HBox.setHgrow(modifier, Priority.ALWAYS);
        HBox.setHgrow(supprimer, Priority.ALWAYS);

        // place les deux actions sur une seule ligne
        HBox actions = new HBox(8, modifier, supprimer);

        fiche.getChildren().add(actions);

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

            alerte("Saisissez le nom de la rue");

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

                chercher.setText("Rechercher l'adresse");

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
                        "Adresse sélectionnée");

                message.getStyleClass().add("succes");

                suggestions.getChildren().add(message);
            });

            suggestions.getChildren().add(choix);
        }

        if (adresses.isEmpty()) {

            Label message = new Label(
                    "Aucune adresse disponible. "
                    + "Saisissez les coordonnées manuellement.");

            message.setWrapText(true);

            suggestions.getChildren().add(message);
        }
    }

    // Ajout ou modification d'une zone

    private void formulaire(Zone z) {

        Label titre = new Label();

        titre.getStyleClass().add("titre");

        TextField nom = new TextField();

        nom.setPromptText("Nom de la rue");

        TextField latitude = new TextField();

        latitude.setPromptText("Latitude");

        TextField longitude = new TextField();

        longitude.setPromptText("Longitude");

        VBox suggestions = new VBox(5);

        CheckBox interdit =
                new CheckBox("Stationnement interdit");

        TextField debut = new TextField("08:00");

        TextField fin = new TextField("18:00");

        TextField motif = new TextField();

        motif.setPromptText(
                "Motif de l'interdiction");

        if (z == null) {

            titre.setText("Ajouter une zone");

            nom.textProperty().addListener(
                    (obs, ancien, nouveau) -> {

                latitude.clear();

                longitude.clear();

                suggestions.getChildren().clear();
            });

        } else {

            titre.setText("Modifier la réglementation");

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
                "Rechercher l'adresse");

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

        Button retour = bouton("← Retour");

        retour.getStyleClass().add("secondaire");

        retour.setOnAction(
                e -> afficher());

        HBox attribution = attribution();

        attribution.setVisible(z == null);

        attribution.setManaged(z == null);

        // regroupe les champs des coordonnees sur une seule ligne
        VBox blocLatitude = new VBox(5,
                new Label("Latitude"), latitude);

        VBox blocLongitude = new VBox(5,
                new Label("Longitude"), longitude);

        blocLatitude.setMinWidth(0);
        blocLongitude.setMinWidth(0);

        HBox.setHgrow(blocLatitude, Priority.ALWAYS);
        HBox.setHgrow(blocLongitude, Priority.ALWAYS);

        HBox coordonnees = new HBox(10,
                blocLatitude, blocLongitude);

        // construit la carte de localisation
        Label localisation = new Label("Localisation");
        localisation.getStyleClass().add("sous-titre");
        localisation.setGraphic(icone("citoyen-position.png", 22));

        chercher.setGraphic(icone("citoyen-recherche.png", 18));
        chercher.setGraphicTextGap(8);

        VBox adresse = new VBox(10,
                localisation,
                new Label("Nom de la rue"),
                nom,
                chercher,
                suggestions,
                aide,
                coordonnees,
                attribution);

        adresse.getStyleClass().add("municipal-carte");

        // regroupe les horaires de restriction
        VBox blocDebut = new VBox(5,
                new Label("Heure de début"), debut);

        VBox blocFin = new VBox(5,
                new Label("Heure de fin"), fin);

        blocDebut.setMinWidth(0);
        blocFin.setMinWidth(0);

        HBox.setHgrow(blocDebut, Priority.ALWAYS);
        HBox.setHgrow(blocFin, Priority.ALWAYS);

        HBox horaires = new HBox(10, blocDebut, blocFin);

        // construit la carte des regles de stationnement
        Label regles = new Label("Réglementation");
        regles.getStyleClass().add("sous-titre");
        regles.setGraphic(icone("citoyen-heure.png", 22));

        VBox restrictions = new VBox(10,
                regles,
                interdit,
                horaires,
                new Label("Motif"),
                motif);

        restrictions.getStyleClass().add("municipal-carte");

        // assemble les deux cartes et les boutons
        VBox contenu = new VBox(12);
        contenu.setAlignment(Pos.TOP_CENTER);
        contenu.setPadding(new Insets(16));

        contenu.getChildren().addAll(
                titre,
                adresse,
                restrictions,
                enregistrer,
                retour);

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

    // charge une icone depuis le dossier images
    private ImageView icone(String nom, int taille) {

        URL fichier = getClass().getResource("images/" + nom);

        ImageView vue = new ImageView();

        // verifie que l'image existe avant de la charger
        if (fichier != null) {

            vue.setImage(new Image(fichier.toExternalForm()));
        }

        // ajuste les dimensions en conservant les proportions
        vue.setFitWidth(taille);
        vue.setFitHeight(taille);
        vue.setPreserveRatio(true);

        return vue;
    }

    // construit un bouton adapte aux dimensions de l'interface
    private Button bouton(String texte) {

        Button b = new Button(texte);

        b.setPrefWidth(340);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinHeight(36);
        b.setWrapText(true);
        b.setGraphicTextGap(8);

        return b;
    }

    private void afficherPage(VBox contenu) {

        ScrollPane scroll = new ScrollPane(contenu);

        scroll.setFitToWidth(true);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        VBox page = new VBox(scroll);
        page.getStyleClass().add("municipal-page");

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
