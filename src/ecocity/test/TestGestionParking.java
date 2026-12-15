package ecocity.test;

import ecocity.controller.ParkingController;
import ecocity.model.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class TestGestionParking {
    private static int total = 0;
    private static int reussis = 0;

    private static void verifier(boolean condition, String message) {
        total++;
        if (condition) {
            reussis++;
            System.out.println("[OK] " + message);
        } else {
            System.out.println("[ERREUR] " + message);
        }
    }

    public static void main(String[] args) {
        ParkingController controller = new ParkingController();
        Citoyen ali = controller.creerCompte("Ali", "22123456",
                "1234", "123 TUN 4567");
        Citoyen autre = controller.creerCompte("Sami", "22123457",
                "1234", "124 TUN 4567");
        Utilisateur g = controller.connecter(
                "Gestionnaire", "99123456", "abcd");
        Utilisateur g2 = controller.connecter(
                "Gestionnaire", "99123457", "abcd");
        Parking p = controller.parkingGestionnaire(g);
        Parking p2 = controller.parkingGestionnaire(g2);
        Place libre = p.getPlaces().get(2);
        Place autrePlace = p.getPlaces().get(3);
        LocalDateTime arrivee = LocalDateTime.now().withSecond(0).withNano(0);

        verifier(controller.getParkings().size() == 2, "Deux parkings");
        ArrayList<Parking> proches = controller.chercher(
                p.getLatitude(), p.getLongitude());
        verifier(proches.get(0) == p, "Tri par distance");
        verifier(p.compterLibres() == 4, "Places libres initiales");
        controller.modifierTarif(g, p, 2500);
        verifier(p.getTarifHoraireMillimes() == 2500, "Tarif modifie");
        try {
            controller.modifierTarif(ali, p, 500);
            verifier(false, "Tarif interdit au citoyen");
        } catch (SecurityException e) {
            verifier(true, "Tarif interdit au citoyen");
        }
        try {
            controller.modifierTarif(g2, p, 500);
            verifier(false, "Autre gestionnaire refuse");
        } catch (SecurityException e) {
            verifier(true, "Autre gestionnaire refuse");
        }

        Reservation r = controller.reserver(ali, p, libre,
                arrivee, 60, new Guichet());
        verifier(libre.getEtat() == Place.Etat.RESERVEE,
                "Place bloquee avant paiement");
        verifier(!r.isPayee() && r.getTicket() == null,
                "Paiement en attente, pas de chrono");
        verifier(r.getPrixMillimes() == 2500, "Prix correct");
        try {
            controller.reserver(autre, p, libre, arrivee, 60, new Carte());
            verifier(false, "Double reservation refusee");
        } catch (IllegalArgumentException e) {
            verifier(true, "Double reservation refusee");
        }
        try {
            controller.reserver(ali, p, autrePlace, arrivee, 60, new Carte());
            verifier(false, "Deuxieme reservation du citoyen refusee");
        } catch (IllegalArgumentException e) {
            verifier(true, "Deuxieme reservation du citoyen refusee");
        }
        try {
            controller.entrer(g, r);
            verifier(false, "Entree sans paiement refusee");
        } catch (IllegalArgumentException e) {
            verifier(true, "Entree sans paiement refusee");
        }
        try {
            controller.payer(g2, r);
            verifier(false, "Paiement par autre gestionnaire refuse");
        } catch (SecurityException e) {
            verifier(true, "Paiement par autre gestionnaire refuse");
        }
        controller.payer(g, r);
        verifier(r.isPayee(), "Paiement guichet confirme");
        controller.entrer(g, r);
        verifier(r.getEtat() == Reservation.Etat.ACTIVE, "Entree validee");
        verifier(r.getTicket() != null && libre.getHeureFin().equals(
                r.getTicket().getDateFin()), "Ticket et place synchronises");
        verifier(r.getTicket().getDateDebut().plusHours(1).equals(
                r.getTicket().getDateFin()), "Duree complete");
        verifier(controller.ticket(ali) == r, "Ticket citoyen");
        try {
            controller.passage(g, p, libre);
            verifier(false, "Sortie directe refusee pour reservation");
        } catch (IllegalArgumentException e) {
            verifier(true, "Sortie directe refusee pour reservation");
        }
        controller.sortir(g, r);
        verifier(libre.estLibre(), "Place liberee");
        verifier(r.getEtat() == Reservation.Etat.TERMINEE, "Etat termine");
        verifier(controller.ticket(ali) == null, "Plus de ticket actif");
        verifier(controller.reservations(ali).contains(r), "Historique citoyen");
        verifier(controller.reservations(g, p).contains(r), "Historique gestionnaire");
        verifier(controller.reservations(g2, p2).isEmpty(), "Historique separe");
        Reservation r2 = controller.reserver(autre, p, libre,
                LocalDateTime.now(), 30, new Carte());
        verifier(r2.isPayee(), "Carte simulee");
        try {
            controller.annuler(ali, r2);
            verifier(false, "Annulation par autre citoyen refusee");
        } catch (SecurityException e) {
            verifier(true, "Annulation par autre citoyen refusee");
        }
        controller.annuler(autre, r2);
        verifier(libre.estLibre() && r2.getEtat() == Reservation.Etat.ANNULEE,
                "Annulation correcte");
        controller.passage(g, p, libre, 30);
        verifier(libre.getEtat() == Place.Etat.OCCUPEE
                && libre.tempsRestant() > 0, "Entree directe avec chrono");
        controller.passage(g, p, libre);
        verifier(libre.estLibre(), "Sortie directe");
        controller.passage(g, p, libre);
        verifier(libre.tempsRestant() == -1, "Duree inconnue");
        controller.passage(g, p, libre);
        verifier(libre.estLibre(), "Liberation finale");
        System.out.println("Tests reussis : " + reussis + "/" + total);
        if (reussis != total) {
            throw new IllegalStateException("Des tests ont echoue");
        }
    }
}
