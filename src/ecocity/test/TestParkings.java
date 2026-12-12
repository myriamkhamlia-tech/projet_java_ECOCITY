package ecocity.test;

import ecocity.model.*;
import java.time.LocalDateTime;

public class TestParkings {

    private static int testsReussis = 0;
    private static int total = 0;

    private static void verifier(
            boolean condition, String message) {

        total++;

        if (condition) {

            testsReussis++;

            System.out.println("[OK] " + message);

        } else {

            System.out.println("[ERREUR] " + message);
        }
    }

    public static void main(String[] args) {

        Parking parking = new Parking(
                "Parking Central",
                "Tunis Centre",
                36.8065,
                10.1815,
                2000);

        Place p1 = new Place(1);
        Place p2 = new Place(2);
        Place p3 = new Place(3);

        parking.ajouterPlace(p1);
        parking.ajouterPlace(p2);
        parking.ajouterPlace(p3);

        verifier(
                parking.compterLibres() == 3,
                "Places libres");

        verifier(
                parking.calculerPrix(60) == 2000,
                "Prix 1 heure");

        verifier(
                parking.calculerPrix(90) == 3000,
                "Prix 1h30");

        verifier(
                parking.calculerDistanceKm(
                        36.8065, 10.1815) == 0,
                "Distance au meme point");

        try {

            parking.ajouterPlace(new Place(1));

            verifier(false,
                    "Numero de place unique");

        } catch (IllegalArgumentException e) {

            verifier(true,
                    "Numero de place unique");
        }

        Citoyen citoyen = new Citoyen(
                "Karim",
                "20000000",
                "1234",
                "C001");

        LocalDateTime arrivee = LocalDateTime.now();

        Guichet guichet = new Guichet();

        Reservation r = new Reservation(
                1, citoyen, parking, p1,
                arrivee, 60, guichet);

        verifier(
                p1.getEtat() == Place.Etat.RESERVEE,
                "Place bloquee avant paiement");

        verifier(
                !r.confirmerPaiement(),
                "Guichet en attente");

        verifier(
                !r.enregistrerEntree(),
                "Entree refusee sans paiement");

        verifier(
                r.getTicket() == null,
                "Pas de ticket actif avant entree");

        try {

            new Reservation(
                    2, citoyen, parking, p1,
                    arrivee, 60, new Carte());

            verifier(false,
                    "Double reservation refusee");

        } catch (IllegalArgumentException e) {

            verifier(true,
                    "Double reservation refusee");
        }

        guichet.confirmerPaiement();

        verifier(
                r.confirmerPaiement() && r.isPayee(),
                "Paiement confirme");

        verifier(
                !r.enregistrerEntree(
                        arrivee.minusMinutes(1)),
                "Entree avant heure refusee");

        LocalDateTime entreeReelle =
                arrivee.plusMinutes(20);

        verifier(
                r.enregistrerEntree(entreeReelle),
                "Entree validee");

        verifier(
                r.getTicket().getDateDebut()
                        .equals(entreeReelle),
                "Chrono demarre a l'entree reelle");

        verifier(
                r.getTicket().getDateFin()
                        .equals(entreeReelle.plusHours(1)),
                "Duree complete conservee");

        verifier(
                p1.getHeureFin().equals(
                        r.getTicket().getDateFin()),
                "Chrono place et ticket identiques");

        verifier(
                r.enregistrerSortie() && p1.estLibre(),
                "Sortie et liberation");

        Reservation r2 = new Reservation(
                3, citoyen, parking, p2,
                arrivee, 60, new Carte());

        verifier(
                r2.confirmerPaiement(),
                "Paiement carte simule");

        verifier(
                r2.annuler() && p2.estLibre(),
                "Annulation et liberation");

        Reservation r3 = new Reservation(
                4, citoyen, parking, p2,
                arrivee, 60, new Guichet());

        verifier(
                r3.annuler() && p2.estLibre(),
                "Annulation avant paiement");

        verifier(
                p3.occuperDirectement(
                        LocalDateTime.now().minusMinutes(1)),
                "Entree directe");

        verifier(
                p3.tempsRestant() == 0,
                "Chrono expire");

        verifier(
                p3.getEtat() == Place.Etat.OCCUPEE,
                "Place reste occupee apres expiration");

        p3.liberer();

        verifier(
                parking.compterLibres() == 3,
                "Toutes les places liberees");

        System.out.println(
                "Tests reussis : "
                + testsReussis + "/" + total);

        if (testsReussis != total) {

            throw new IllegalStateException(
                    "Des tests ont echoue");
        }
    }
}