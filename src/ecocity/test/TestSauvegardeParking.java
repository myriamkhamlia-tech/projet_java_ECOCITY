package ecocity.test;

import ecocity.controller.ParkingController;
import ecocity.model.*;
import ecocity.service.Sauvegarde;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;

public class TestSauvegardeParking {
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
        File fichier = null;
        try {
            fichier = File.createTempFile("test_parking_", ".dat");
            ParkingController c = new ParkingController();
            Citoyen ali = c.creerCompte("Ali", "22123456",
                    "1234", "123 TUN 4567");
            Citoyen sami = c.creerCompte("Sami", "22123457",
                    "1234", "124 TUN 4567");
            Utilisateur g = c.connecter("Gestionnaire", "99123456", "abcd");
            Parking p = c.parkingGestionnaire(g);
            c.modifierTarif(g, p, 3000);
            LocalDateTime arrivee = LocalDateTime.now().withSecond(0).withNano(0);
            Reservation r = c.reserver(ali, p, p.getPlaces().get(2),
                    arrivee, 60, new Carte());
            c.entrer(g, r);
            LocalDateTime debut = r.getTicket().getDateDebut();
            LocalDateTime fin = r.getTicket().getDateFin();
            c.reserver(sami, p, p.getPlaces().get(3),
                    LocalDateTime.now(), 30, new Guichet());
            Sauvegarde.enregistrer(c, fichier);
            ParkingController charge = Sauvegarde.charger(fichier);
            Citoyen a = (Citoyen) charge.connecter("Citoyen", "22123456", "1234");
            Citoyen s = (Citoyen) charge.connecter("Citoyen", "22123457", "1234");
            Utilisateur gestionnaire = charge.connecter("Gestionnaire",
                    "99123456", "abcd");
            Parking parking = charge.parkingGestionnaire(gestionnaire);
            Reservation active = charge.ticket(a);
            Reservation attente = charge.ticket(s);
            verifier(active != null && active.getEtat() == Reservation.Etat.ACTIVE,
                    "Reservation active retrouvee");
            verifier(active.isPayee(), "Paiement conserve");
            verifier(active.getTicket().getDateDebut().equals(debut), "Debut conserve");
            verifier(active.getTicket().getDateFin().equals(fin), "Fin conservee");
            verifier(active.getPlace() == parking.getPlaces().get(2),
                    "Place partagee apres chargement");
            verifier(active.getPlace().getEtat() == Place.Etat.OCCUPEE,
                    "Etat occupe conserve");
            verifier(active.getPlace().getHeureFin().equals(fin), "Chrono conserve");
            verifier(parking.getTarifHoraireMillimes() == 3000, "Tarif conserve");
            verifier(attente != null && !attente.isPayee()
                    && attente.getEtat() == Reservation.Etat.RESERVEE,
                    "Reservation guichet conservee");
            verifier(attente.getTicket() == null, "Pas de chrono avant entree");
            charge.payer(gestionnaire, attente);
            verifier(attente.isPayee(), "Paiement possible apres chargement");
            charge.sortir(gestionnaire, active);
            verifier(parking.getPlaces().get(2).estLibre(), "Sortie apres chargement");
            Sauvegarde.enregistrer(charge, fichier);
            ParkingController dernier = Sauvegarde.charger(fichier);
            Citoyen dernierAli = (Citoyen) dernier.connecter("Citoyen", "22123456", "1234");
            verifier(dernier.ticket(dernierAli) == null
                    && dernier.reservations(dernierAli).size() == 1,
                    "Historique conserve apres sortie");
            System.out.println("Tests reussis : " + reussis + "/" + total);
            if (reussis != total) {
                throw new IllegalStateException("Des tests ont echoue");
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Erreur de sauvegarde", e);
        } finally {
            if (fichier != null && fichier.exists()) {
                fichier.delete();
            }
        }
    }
}
