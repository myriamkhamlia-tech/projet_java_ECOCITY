
package ecocity.view;

import ecocity.controller.ParkingController;
import ecocity.model.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.DateTimeException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class EspaceParking {
    private ParkingController controller;
    private Utilisateur citoyen;
    private NavigationParking navigation;
    private double latitude;
    private double longitude;
    private LocalDateTime arrivee;
    private int minutes;
    private Place placeChoisie;

    public EspaceParking(ParkingController controller,
            Utilisateur citoyen, NavigationParking navigation) {
        this.controller = controller;
        this.citoyen = citoyen;
        this.navigation = navigation;
    }

    // Liste des parkings, tries par distance
    public void afficher(double latitude, double longitude,
            LocalDateTime arrivee, int minutes) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.arrivee = arrivee;
        this.minutes = minutes;
        afficherListe();
    }

    private void afficherListe() {
        VBox contenu = page("Parkings à proximité");
        contenu.getChildren().add(info(
                "Parkings de demonstration. Distance a vol d'oiseau."));
        try {
            ArrayList<Parking> parkings =
                    controller.chercher(latitude, longitude);

            for (Parking p : parkings) {
                VBox fiche = carte();
                Label nom = titre(p.getNom());

                long distance = Math.round(
                        p.calculerDistanceKm(latitude, longitude) * 1000);

                Button voir = bouton("Voir le parking");
                voir.setOnAction(e -> afficherParking(p));

                Button route = secondaire("Voir l'itinéraire");
                route.setOnAction(e -> itineraire(p));

                fiche.getChildren().addAll(nom, info(p.getAdresse()),
                        info(distance + " m (approx.)"),
                        info(prix(p.getTarifHoraireMillimes()) + " / heure"),
                        new Label(p.compterLibres() + " places libres"),
                        voir, route);

                contenu.getChildren().add(fiche);
            }

            if (parkings.isEmpty()) {
                contenu.getChildren().add(info("Aucun parking disponible."));
            }

        } catch (IllegalArgumentException e) {
            contenu.getChildren().add(info(e.getMessage()));
        }

        ajouterNavigation(contenu);
        afficherPage(contenu);
    }

    // Plan et selection d'une place
    private void afficherParking(Parking p) {
        placeChoisie = null;
        VBox contenu = page(p.getNom());

        Button route = secondaire("Voir l'itinéraire");
        route.setOnAction(e -> itineraire(p));

        Label selection = info("Sélectionnez une place libre");
        VBox details = carte();
        details.getChildren().add(selection);

        Button reserver = bouton("Reserver ma place");
        reserver.setDisable(true);

        PlanParking plan = new PlanParking(p, place -> {
            placeChoisie = null;
            details.getChildren().clear();

            if (place.estLibre()) {
                placeChoisie = place;
                selection.setText(
                        "Place P" + place.getNumero() + " choisie");
                details.getChildren().add(selection);
                reserver.setDisable(false);

            } else {
                reserver.setDisable(true);
                selection.setText("Place P" + place.getNumero() + " : "
                        + place.getEtat());
                details.getChildren().add(selection);

                if (place.getEtat() == Place.Etat.OCCUPEE) {
                    details.getChildren().addAll(
                            new Chronometre(place, false),
                            info("La sortie doit etre confirmee par le gestionnaire."));
                } else {
                    details.getChildren().add(
                            info("En attente d'arrivee."));
                }
            }
        });

        DatePicker jour = new DatePicker(arrivee.toLocalDate());
        jour.setMaxWidth(Double.MAX_VALUE);

        TextField heure = new TextField(arrivee.toLocalTime()
                .format(DateTimeFormatter.ofPattern("HH:mm")));

        ComboBox<Integer> duree = new ComboBox<>();
        duree.getItems().addAll(30, 60, 90, 120, 180, 240);

        if (!duree.getItems().contains(minutes)) {
            duree.getItems().add(minutes);
        }

        duree.setValue(minutes);
        duree.setMaxWidth(Double.MAX_VALUE);

        Label total = titre("Total : " + prix(p.calculerPrix(minutes)));

        duree.setOnAction(e -> total.setText("Total : "
                + prix(p.calculerPrix(duree.getValue()))));

        reserver.setOnAction(e -> {
            try {
                if (placeChoisie == null || !placeChoisie.estLibre()) {
                    throw new IllegalArgumentException(
                            "Choisir une place libre");
                }

                if (jour.getValue() == null) {
                    throw new IllegalArgumentException("Date obligatoire");
                }

                LocalDateTime date = jour.getValue().atTime(
                        LocalTime.parse(heure.getText().trim()));

                LocalDateTime maintenant = LocalDateTime.now()
                        .withSecond(0).withNano(0);

                if (date.isBefore(maintenant)) {
                    throw new IllegalArgumentException(
                            "Date d'arrivee depassee");
                }

                arrivee = date;
                minutes = duree.getValue();
                afficherPaiement(p, placeChoisie);

            } catch (DateTimeException ex) {
                alerte("Heure invalide : HH:mm");

            } catch (IllegalArgumentException ex) {
                alerte(ex.getMessage());
            }
        });

        Button retour = secondaire("Retour aux parkings");
        retour.setOnAction(e -> afficherListe());
        retour.getStyleClass().add("parking-retour");

        contenu.getChildren().addAll(info(p.getAdresse()), route, plan,
                details, info("Tarif horaire : "
                + prix(p.getTarifHoraireMillimes())),
                new Label("Date d'arrivée"), jour,
                new Label("Heure d'arrivée"), heure,
                new Label("Durée du stationnement (min)"), duree,
                total, reserver, retour);

        ajouterNavigation(contenu);
        afficherPage(contenu);
        contenu.getChildren().addAll(info(p.getAdresse()), route, plan,
                details, info("Tarif horaire : "
                + prix(p.getTarifHoraireMillimes())),
                new Label("Date d'arrivée"), jour,
                new Label("Heure d'arrivée"), heure,
                new Label("Durée du stationnement (min)"), duree,
                total, reserver, retour);

        ajouterNavigation(contenu);
        afficherPage(contenu);
    }

    // Paiement et reservation
    private void afficherPaiement(Parking p, Place place) {
        VBox contenu = page("Kifech theb tkhalles ?");
        VBox fiche = carte();

        fiche.getChildren().addAll(titre(p.getNom()),
                new Label("Place P" + place.getNumero()),
                info("Arrivee : " + date(arrivee)),
                info("Duree : " + minutes + " min"),
                titre(prix(p.calculerPrix(minutes))));

        RadioButton carte =
                new RadioButton("Carte bancaire (simulation)");
        RadioButton guichet =
                new RadioButton("Paiement au guichet");

        ToggleGroup modes = new ToggleGroup();
        carte.setToggleGroup(modes);
        guichet.setToggleGroup(modes);
        guichet.setSelected(true);

        Button confirmer = bouton("Confirmer la reservation");

        confirmer.setOnAction(e -> {
            try {
                Paiement paiement;

                if (carte.isSelected()) {
                    paiement = new Carte();
                } else {
                    paiement = new Guichet();
                }

                Reservation r = controller.reserver(citoyen, p, place,
                        arrivee, minutes, paiement);

                confirmer.setDisable(true);
                sauvegarder();
                afficherTicket(r);

            } catch (IllegalArgumentException | SecurityException ex) {
                alerte(ex.getMessage());
            }
        });

        Button retour = secondaire("Retour");
        retour.setOnAction(e -> afficherParking(p));
        retour.getStyleClass().add("parking-retour");
        contenu.getChildren().addAll(fiche, carte, guichet,
                info("Aucun paiement bancaire reel."),
                confirmer, retour);

        ajouterNavigation(contenu);
        afficherPage(contenu);
    }

    // Google Maps : itineraire vers l'entree du parking
    private void itineraire(Parking p) {
        String url = "https://www.google.com/maps/dir/?api=1"
                + "&destination=" + p.getLatitude() + "," + p.getLongitude()
                + "&travelmode=driving";

        navigation.ouvrirLien(url);
    }

    // Historique personnel
    public void afficherTickets() {
        VBox contenu = page("Mes tickets");
        ArrayList<Reservation> liste = controller.reservations(citoyen);

        for (int i = liste.size() - 1; i >= 0; i--) {
            Reservation r = liste.get(i);
            VBox fiche = carte();

            fiche.getChildren().addAll(titre(r.getParking().getNom()),
                    info("P" + r.getPlace().getNumero() + " | " + r.getEtat()),
                    info(date(r.getDateArrivee())));

            if (r.getEtat() == Reservation.Etat.ACTIVE) {
                fiche.getChildren().add(new Chronometre(
                        r.getTicket(), true));
            }

            Button voir = bouton("Voir ticket " + r.getId());
            voir.setOnAction(e -> afficherTicket(r));

            fiche.getChildren().add(voir);
            contenu.getChildren().add(fiche);
        }

        if (liste.isEmpty()) {
            contenu.getChildren().add(info("Aucune reservation."));
        }

        ajouterNavigation(contenu);
        afficherPage(contenu);
    }

    // Ticket numerique
    private void afficherTicket(Reservation r) {
        VBox contenu = page("Ticket R" + r.getId());
        VBox fiche = carte();

        fiche.getChildren().addAll(titre(r.getEtat().toString()),
                new Label(r.getParking().getNom()),
                info("Place : P" + r.getPlace().getNumero()),
                info("Matricule : " + r.getCitoyen().getMatricule()),
                info("Arrivee prevue : " + date(r.getDateArrivee())),
                info("Duree : " + r.getDureeMinutes() + " min"),
                info("Montant : " + prix(r.getPrixMillimes())),
                info(r.getPaiement().getNom()),
                info(r.isPayee()
                        ? "Paiement confirme" : "Paiement en attente"));

        Ticket t = r.getTicket();

        if (t != null) {
            fiche.getChildren().addAll(
                    info("Entree : " + date(t.getDateDebut())),
                    info("Fin prevue : " + date(t.getDateFin())));
        }

        if (r.getEtat() == Reservation.Etat.ACTIVE && t != null) {
            Chronometre chrono = new Chronometre(t, true);
            chrono.getStyleClass().add("chrono-personnel");

            fiche.getChildren().addAll(
                    new Label("Temps restant"), chrono,
                    info("La place reste occupee jusqu'a la sortie validee."));

        } else if (r.getEtat() == Reservation.Etat.RESERVEE) {
            fiche.getChildren().add(
                    info("Le chrono demarre a l'entree reelle."));
        }

        contenu.getChildren().add(fiche);

        if (r.getEtat() == Reservation.Etat.RESERVEE
                || r.getEtat() == Reservation.Etat.ACTIVE) {

            Button route = secondaire("Voir l'itinéraire");
            route.setOnAction(e -> itineraire(r.getParking()));
            contenu.getChildren().add(route);
        }

        if (r.getEtat() == Reservation.Etat.RESERVEE) {
            Button annuler = secondaire("Annuler la reservation");

            annuler.setOnAction(e -> {
                if (confirmer("Annuler cette reservation ?")) {
                    try {
                        controller.annuler(citoyen, r);
                        sauvegarder();
                        afficherTicket(r);

                    } catch (IllegalArgumentException | SecurityException ex) {
                        alerte(ex.getMessage());
                    }
                }
            });

            contenu.getChildren().add(annuler);
        }

        Button retour = secondaire("Retour a mes tickets");
        retour.setOnAction(e -> afficherTickets());
        contenu.getChildren().add(retour);

        ajouterNavigation(contenu);
        afficherPage(contenu);
    }

    // Bloc appele par l'espace citoyen de Mariem
    public VBox stationnementActif() {
        Reservation r = controller.ticket((Citoyen) citoyen);

        if (r == null || r.getEtat() != Reservation.Etat.ACTIVE) {
            return null;
        }

        VBox fiche = carte();
        fiche.getStylesheets().add(getClass().getResource("parkings.css")
                .toExternalForm());

        Chronometre chrono = new Chronometre(
                r.getTicket(), true);
        chrono.getStyleClass().add("chrono-personnel");

        Button voir = bouton("Voir mon ticket");
        voir.setOnAction(e -> afficherTicket(r));

        fiche.getChildren().addAll(titre("Stationnement en cours"),
                info(r.getParking().getNom() + " | P"
                        + r.getPlace().getNumero()),
                new Label("Wa9t elli mezellek"), chrono, voir);

        return fiche;
    }

    // Methodes utilitaires
    private String prix(long millimes) {
        return String.format(Locale.US, "%.3f DT", millimes / 1000.0);
    }

    private String date(LocalDateTime valeur) {
        return valeur.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private VBox page(String nom) {
        VBox v = new VBox(12);
        v.setPadding(new Insets(20));
        v.getChildren().add(titre(nom));
        return v;
    }

    private VBox carte() {
        VBox v = new VBox(9);
        v.getStyleClass().add("parking-card");
        return v;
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


 // affiche les boutons de navigation sur une seule ligne
    private void ajouterNavigation(VBox contenu) {

        Button accueil = secondaire("Accueil");
        accueil.setOnAction(e -> navigation.retourCitoyen());

        Button tickets = secondaire("Mes tickets");
        tickets.setOnAction(e -> afficherTickets());

        Button quitter = secondaire("Quitter");
        quitter.setOnAction(e -> navigation.deconnexion());

        accueil.getStyleClass().add("parking-navigation");
        tickets.getStyleClass().add("parking-navigation");
        quitter.getStyleClass().add("parking-navigation");

        accueil.setPrefWidth(100);
        tickets.setPrefWidth(100);
        quitter.setPrefWidth(100);

        accueil.setMinWidth(0);
        tickets.setMinWidth(0);
        quitter.setMinWidth(0);

        HBox.setHgrow(accueil, Priority.ALWAYS);
        HBox.setHgrow(tickets, Priority.ALWAYS);
        HBox.setHgrow(quitter, Priority.ALWAYS);

        HBox barre = new HBox(8, accueil, tickets, quitter);

        contenu.getChildren().add(barre);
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

    private void sauvegarder() {
        if (!navigation.enregistrerDonnees()) {
            alerte("Operation effectuee, mais sauvegarde non confirmee.");
        }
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
