package ecocity.view;

import ecocity.controller.ParkingController;
import ecocity.model.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class EspaceGestionnaire {
    private ParkingController controller;
    private Utilisateur gestionnaire;
    private NavigationParking navigation;

    public EspaceGestionnaire(ParkingController controller,
            Utilisateur gestionnaire, NavigationParking navigation) {
        this.controller = controller;
        this.gestionnaire = gestionnaire;
        this.navigation = navigation;
    }

 // affiche le tableau de bord du gestionnaire
    public void afficher() {

        try {

            // recupere le parking associe au compte du gestionnaire
            Parking p = controller.parkingGestionnaire(gestionnaire);

            VBox contenu = new VBox(12);
            contenu.setPadding(new Insets(16));

         // affiche le nom du gestionnaire avec une icone de bienvenue
            Label bienvenue = info("Marhbe " + gestionnaire.getNom());
            bienvenue.setGraphic(icone("bonjour.png", 18));
            bienvenue.setContentDisplay(ContentDisplay.RIGHT);

            // regroupe le message de bienvenue et le titre
            VBox textes = new VBox(5,
                    bienvenue,
                    titre("Espace gestionnaire"));

            HBox.setHgrow(textes, Priority.ALWAYS);

            // place le logo a droite du titre
            HBox entete = new HBox(10,
                    textes, icone("location.png", 45));

            entete.setAlignment(Pos.CENTER_LEFT);

            contenu.getChildren().addAll(
                    entete, enteteParking(p));

            // affiche le plan et permet de gerer les passages directs
            PlanParking plan = new PlanParking(
                    p, place -> passage(p, place));

            contenu.getChildren().addAll(
                    plan,
                    info("Sélectionnez une place pour gérer les passages directs."));

         // ajoute une icone au titre des reservations
            Label reservations = titre("Réservations en cours");
            reservations.setGraphic(icone("citoyen-calendrier.png", 22));
            reservations.setGraphicTextGap(8);

            contenu.getChildren().add(reservations);
            boolean trouve = false;

            for (Reservation r : controller.reservations(gestionnaire, p)) {

                if (estEnCours(r)) {
                    contenu.getChildren().add(ficheReservation(r));
                    trouve = true;
                }
            }

            // affiche un message si aucune reservation n'est en cours
            if (!trouve) {
                contenu.getChildren().add(
                        info("Aucune réservation en cours."));
            }

         // ajoute une icone a la rubrique historique
            Label historique = titre("Historique");
            historique.setGraphic(icone("citoyen-ticket.png", 22));
            historique.setGraphicTextGap(8);

            contenu.getChildren().add(historique);

            trouve = false;

            for (Reservation r : controller.reservations(gestionnaire, p)) {

                if (!estEnCours(r)) {
                    contenu.getChildren().add(ficheReservation(r));
                    trouve = true;
                }
            }

            if (!trouve) {
                contenu.getChildren().add(
                        info("Aucune réservation terminée."));
            }

            // permet au gestionnaire de fermer sa session
            Button quitter = secondaire("Déconnexion");
         // ajoute une icone au bouton de deconnexion
            quitter.setGraphic(icone("citoyen-quitter.png", 20));
            quitter.setGraphicTextGap(8);
            quitter.setOnAction(e -> navigation.deconnexion());

            contenu.getChildren().add(quitter);

            afficherPage(contenu);

        } catch (IllegalArgumentException | SecurityException ex) {

            // affiche le message d'erreur et ferme la session
            alerte(ex.getMessage());
            navigation.deconnexion();
        }
    }
    
 // construit la carte contenant le nom et le tarif du parking
    private VBox enteteParking(Parking p) {

        // affiche le nom du parking
        Label nom = new Label(p.getNom());
        nom.getStyleClass().add("gestion-nom");

        // affiche le tarif horaire actuel
        Label indication = new Label("Tarif horaire");
        indication.getStyleClass().add("gestion-indication");

        Label montant = new Label(
                prix(p.getTarifHoraireMillimes()) + "/h");

        montant.getStyleClass().add("gestion-montant");

        VBox informations = new VBox(4, indication, montant);

        HBox.setHgrow(informations, Priority.ALWAYS);

        // permet de modifier le tarif du parking
        Button tarif = bouton("Modifier");
        tarif.setMaxWidth(100);
        tarif.setOnAction(e -> modifierTarif(p));

        // place le tarif et son bouton sur la meme ligne
        HBox ligne = new HBox(10, informations, tarif);
        ligne.setAlignment(Pos.CENTER_LEFT);

        VBox entete = new VBox(12, nom, ligne);
        entete.getStyleClass().add("gestion-entete");

        return entete;
    }

    private boolean estEnCours(Reservation r) {
        return r.getEtat() == Reservation.Etat.RESERVEE
                || r.getEtat() == Reservation.Etat.ACTIVE;
    }

 // construit une fiche contenant les informations de la reservation
    private VBox ficheReservation(Reservation r) {

        VBox fiche = new VBox(9);
        fiche.getStyleClass().add("parking-card");

        // affiche le numero de reservation et le numero de la place
        Label reference = titre("R" + r.getId()
                + " | P" + r.getPlace().getNumero());

        Label etat = new Label(r.getEtat().toString());
        etat.getStyleClass().add("gestion-etat");

        // applique une couleur selon l'etat de la reservation
        if (r.getEtat() == Reservation.Etat.ACTIVE) {

            etat.getStyleClass().add("gestion-actif");

        } else if (r.getEtat() == Reservation.Etat.RESERVEE) {

            etat.getStyleClass().add("gestion-reserve");
        }

        HBox.setHgrow(reference, Priority.ALWAYS);
        reference.setMaxWidth(Double.MAX_VALUE);

        HBox entete = new HBox(8, reference, etat);
        entete.setAlignment(Pos.CENTER_LEFT);

        // affiche les informations du citoyen
        Label nom = new Label(r.getCitoyen().getNom());
        nom.getStyleClass().add("gestion-client");

        Label paiement = new Label();

        // distingue les paiements confirmes des paiements en attente
        if (r.isPayee()) {

            paiement.setText("Paiement confirmé");
            paiement.getStyleClass().add("gestion-actif");

        } else {

            paiement.setText("Paiement en attente");
            paiement.getStyleClass().add("gestion-reserve");
        }

        paiement.getStyleClass().add("gestion-etat");

        // regroupe les informations de la reservation
        fiche.getChildren().addAll(
                entete,
                nom,
                info("Matricule : " + r.getCitoyen().getMatricule()),
                info("Arrivée : " + r.getDateArrivee().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))),
                info("Durée : " + r.getDureeMinutes() + " min"),
                info("Montant : " + prix(r.getPrixMillimes())),
                paiement);

        // affiche les actions disponibles pour une place reservee
        if (r.getEtat() == Reservation.Etat.RESERVEE) {

            // permet de confirmer le paiement au guichet
            if (!r.isPayee()) {

                Button payer = bouton("Confirmer le paiement");
                payer.setOnAction(e -> payer(r));

                fiche.getChildren().add(payer);
            }

            // autorise la validation de l'entree apres le paiement
            Button entree = bouton("Valider l'entrée");
            entree.setDisable(!r.isPayee());
            entree.setOnAction(e -> entrer(r));

            fiche.getChildren().add(entree);

        } else if (r.getEtat() == Reservation.Etat.ACTIVE) {

            // affiche le temps restant du stationnement actif
            Chronometre chrono = new Chronometre(
                    r.getTicket(), false);

            chrono.getStyleClass().add("chrono-personnel");

            VBox temps = new VBox(5,
                    new Label("Temps restant"), chrono);

            temps.setAlignment(Pos.CENTER);
            temps.getStyleClass().add("gestion-chrono");

            // permet de confirmer la sortie et de liberer la place
            Button sortie = bouton("Valider la sortie");
            sortie.setOnAction(e -> sortir(r));

            fiche.getChildren().addAll(temps, sortie);
        }

        return fiche;
    }

    private void payer(Reservation r) {
        if (!confirmer("Le paiement au guichet a-t-il ete recu ?")) {
            return;
        }
        try {
            controller.payer(gestionnaire, r);
            sauvegarderEtActualiser();
        } catch (IllegalArgumentException | SecurityException e) {
            alerte(e.getMessage());
        }
    }

    private void entrer(Reservation r) {
        if (!confirmer("Confirmer l'arrivee reelle du vehicule ?")) {
            return;
        }
        try {
            controller.entrer(gestionnaire, r);
            sauvegarderEtActualiser();
        } catch (IllegalArgumentException | SecurityException e) {
            alerte(e.getMessage());
        }
    }

    private void sortir(Reservation r) {
        if (!confirmer("Le vehicule est-il reellement sorti ?")) {
            return;
        }
        try {
            controller.sortir(gestionnaire, r);
            sauvegarderEtActualiser();
        } catch (IllegalArgumentException | SecurityException e) {
            alerte(e.getMessage());
        }
    }

    // Passage direct : ne jamais modifier une reservation active
    private void passage(Parking p, Place place) {
        try {
            for (Reservation r : controller.reservations(gestionnaire, p)) {
                if (r.getPlace() == place && estEnCours(r)) {
                    alerte("Utiliser la fiche de reservation R" + r.getId());
                    return;
                }
            }
            if (place.estLibre()) {
                TextInputDialog d = new TextInputDialog("60");
                d.setHeaderText("Entree directe - P" + place.getNumero());
                d.setContentText("Duree en minutes (0 = inconnue) :");
                Optional<String> resultat = d.showAndWait();
                if (!resultat.isPresent()) {
                    return;
                }
                int duree = Integer.parseInt(resultat.get().trim());
                controller.passage(gestionnaire, p, place, duree);
                sauvegarderEtActualiser();
            } else if (place.getEtat() == Place.Etat.OCCUPEE) {
                if (confirmer("Confirmer la sortie de P" + place.getNumero() + " ?")) {
                    controller.passage(gestionnaire, p, place);
                    sauvegarderEtActualiser();
                }
            } else {
                alerte("Place reservee.");
            }
        } catch (NumberFormatException e) {
            alerte("Duree invalide");
        } catch (IllegalArgumentException | SecurityException e) {
            alerte(e.getMessage());
        }
    }

    private void modifierTarif(Parking p) {
        TextInputDialog d = new TextInputDialog(
                String.valueOf(p.getTarifHoraireMillimes()));
        d.setHeaderText("Tarif horaire en millimes (2000 = 2 DT)");
        d.setContentText("Nouveau tarif :");
        Optional<String> resultat = d.showAndWait();
        if (resultat.isPresent()) {
            try {
                int tarif = Integer.parseInt(resultat.get().trim());
                controller.modifierTarif(gestionnaire, p, tarif);
                sauvegarderEtActualiser();
            } catch (NumberFormatException e) {
                alerte("Tarif invalide");
            } catch (IllegalArgumentException | SecurityException e) {
                alerte(e.getMessage());
            }
        }
    }

    private void sauvegarderEtActualiser() {
        if (!navigation.enregistrerDonnees()) {
            alerte("Operation effectuee, mais sauvegarde non confirmee.");
        }
        afficher();
    }

    private String prix(long millimes) {
        return String.format(Locale.US, "%.3f DT", millimes / 1000.0);
    }
  // charge une icone depuis le dossier images
    private ImageView icone(String nom, int taille) {

        Image image = new Image(getClass()
                .getResourceAsStream("images/" + nom));

        ImageView vue = new ImageView(image);

        // ajuste la taille en conservant les proportions
        vue.setFitWidth(taille);
        vue.setFitHeight(taille);
        vue.setPreserveRatio(true);

        return vue;
    }
    private Label titre(String texte) {
        Label l = new Label(texte);
        l.getStyleClass().add("parking-titre");
        l.setWrapText(true);
        return l;
    }

    private Label info(String texte) {
        Label l = new Label(texte);
        l.getStyleClass().add("parking-info");
        l.setWrapText(true);
        return l;
    }

    private Button bouton(String texte) {
        Button b = new Button(texte);
        b.getStyleClass().add("parking-bouton");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setWrapText(true);
        return b;
    }

    private Button secondaire(String texte) {
        Button b = bouton(texte);
        b.getStyleClass().add("parking-secondaire");
        return b;
    }

    private void afficherPage(VBox contenu) {
        ScrollPane scroll = new ScrollPane(contenu);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox page = new VBox(scroll);
        page.getStyleClass().add("parking-page");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        page.getStylesheets().add(getClass().getResource("parkings.css")
                .toExternalForm());
        navigation.afficher(page);
    }

    private void alerte(String message) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    private boolean confirmer(String texte) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texte,
                ButtonType.OK, ButtonType.CANCEL);
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
