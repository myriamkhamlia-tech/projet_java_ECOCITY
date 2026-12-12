package ecocity.test;

import ecocity.model.*;
import java.time.LocalDateTime;

public class TestParkings {

    private static int testsReussis = 0;

    private static void verifier(boolean condition, String message) {
        if (condition) {
            testsReussis++;
            System.out.println("[OK] " + message);
        } else {
            System.out.println("[ERREUR] " + message);
        }
    }

    public static void main(String[] args) {

        System.out.println("=== TESTS ECOCITY ===");

        // Test 1 : Création du parking
        Parking parking = new Parking(
                "Parking Central", "Tunis Centre",
                36.8065, 10.1815, 2000
        );

        verifier(parking.getNom().equals("Parking Central"),
                "Création du parking");

        // Test 2 : Ajout des places
        Place place1 = new Place(1);
        Place place2 = new Place(2);

        parking.ajouterPlace(place1);
        parking.ajouterPlace(place2);

        verifier(parking.getPlaces().size() == 2,
                "Ajout des places");

        // Test 3 : Compter les places libres
        verifier(parking.compterLibres() == 2,
                "Comptage des places libres");

        // Test 4 : Réserver une place
        verifier(place1.reserver(LocalDateTime.now().plusHours(1)),
                "Réservation d'une place");

        // Test 5 : Empêcher une deuxième réservation
        verifier(!place1.reserver(LocalDateTime.now().plusHours(2)),
                "Protection contre la double réservation");

        // Test 6 : Occuper une place
        verifier(place1.occuper(),
                "Occupation d'une place");

        // Test 7 : Libérer une place
        place1.liberer();

        verifier(place1.getEtat() == Place.Etat.LIBRE,
                "Libération d'une place");

        // Test 8 : Calcul du prix
        verifier(parking.calculerPrix(60) == 2000,
                "Calcul du prix pour une heure");

        // Test 9 : Paiement par carte
        Carte carte = new Carte();

        verifier(carte.payer() && carte.isPaiementEffectue(),
                "Paiement simulé par carte");

        // Test 10 : Paiement au guichet
        Guichet guichet = new Guichet();

        verifier(!guichet.payer(),
                "Paiement au guichet en attente");

        guichet.confirmerPaiement();

        verifier(guichet.payer(),
                "Confirmation du paiement au guichet");

        // Test 11 : Création d'une réservation
        Citoyen citoyen = new Citoyen(
                "Karim", "20000000", "1234", "C001"
        );

        Place place3 = new Place(3);
        parking.ajouterPlace(place3);

        LocalDateTime arrivee = LocalDateTime.now();

        Reservation reservation = new Reservation(
                1, citoyen, parking, place3,
                arrivee, 60, new Carte()
        );

        verifier(reservation.getEtat() == Reservation.Etat.RESERVEE,
                "Création d'une réservation");

        // Test 12 : Confirmation et entrée
        verifier(reservation.confirmerPaiement(),
                "Confirmation de la réservation");

        verifier(reservation.enregistrerEntree(),
                "Enregistrement de l'entrée");

        // Test 13 : Sortie et fin de réservation
        verifier(reservation.enregistrerSortie(),
                "Enregistrement de la sortie");

        verifier(reservation.getEtat() == Reservation.Etat.TERMINEE,
                "Fin de la réservation");

        System.out.println("\nTests réussis : " + testsReussis);
    }
}
