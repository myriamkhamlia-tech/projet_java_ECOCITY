
package ecocity.view;

import ecocity.controller.ParkingController;
import ecocity.model.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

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

    public void afficher() {
        try {
            Parking p = controller.parkingGestionnaire(gestionnaire);
            VBox contenu = new VBox(12);
            contenu.setPadding(new Insets(20));
            contenu.getChildren().addAll(titre("Espace gestionnaire"),
                    info("Marhbe " + gestionnaire.getNom()), titre(p.getNom()));
            PlanParking plan = new PlanParking(p, place -> passage(p, place));
            contenu.getChildren().addAll(plan,
                    info("Cliquer sur une place pour gerer les passages directs."),
                    new Label("Tarif : " + prix(p.getTarifHoraireMillimes()) + "/h"));
            Button tarif = secondaire("Baddel el tarif");
            tarif.setOnAction(e -> modifierTarif(p));
            contenu.getChildren().addAll(tarif, titre("Reservations en cours"));
            boolean trouve = false;
            for (Reservation r : controller.reservations(gestionnaire, p)) {
                if (estEnCours(r)) {
                    contenu.getChildren().add(ficheReservation(r));
                    trouve = true;
                }
            }
            if (!trouve) {
                contenu.getChildren().add(info("Aucune reservation en cours."));
            }
            contenu.getChildren().add(titre("Historique"));
            trouve = false;
            for (Reservation r : controller.reservations(gestionnaire, p)) {
                if (!estEnCours(r)) {
                    contenu.getChildren().add(ficheReservation(r));
                    trouve = true;
                }
            }
            if (!trouve) {
                contenu.getChildren().add(info("Aucune reservation terminee."));
            }
            Button quitter = secondaire("Deconnexion");
            quitter.setOnAction(e -> navigation.deconnexion());
            contenu.getChildren().add(quitter);
            afficherPage(contenu);
        } catch (IllegalArgumentException | SecurityException ex) {
            alerte(ex.getMessage());
            navigation.deconnexion();
        }
    }

    private boolean estEnCours(Reservation r) {
        return r.getEtat() == Reservation.Etat.RESERVEE
                || r.getEtat() == Reservation.Etat.ACTIVE;
    }

    private VBox ficheReservation(Reservation r) {
        VBox fiche = new VBox(9);
        fiche.getStyleClass().add("parking-card");
        fiche.getChildren().addAll(titre("R" + r.getId() + " | P"
                + r.getPlace().getNumero()),
                new Label(r.getCitoyen().getNom()),
                info("Matricule : " + r.getCitoyen().getMatricule()),
                info("Arrivee : " + r.getDateArrivee().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))),
                info("Duree : " + r.getDureeMinutes() + " min"),
                info(r.getEtat() + " | " + prix(r.getPrixMillimes())),
                info(r.isPayee() ? "Paye" : "Paiement en attente"));
        if (r.getEtat() == Reservation.Etat.RESERVEE) {
            if (!r.isPayee()) {
                Button payer = bouton("Confirmer paiement au guichet");
                payer.setOnAction(e -> payer(r));
                fiche.getChildren().add(payer);
            }
            Button entree = bouton("Valider l'entree");
            entree.setDisable(!r.isPayee());
            entree.setOnAction(e -> entrer(r));
            fiche.getChildren().add(entree);
        } else if (r.getEtat() == Reservation.Etat.ACTIVE) {
            Chronometre chrono = new Chronometre(
                    r.getTicket()::tempsRestant, false);
            chrono.getStyleClass().add("chrono-personnel");
            Button sortie = bouton("Valider la sortie");
            sortie.setOnAction(e -> sortir(r));
            fiche.getChildren().addAll(chrono, sortie);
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
