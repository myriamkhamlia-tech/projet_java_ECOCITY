package ecocity.test;

import ecocity.controller.ParkingController;
import ecocity.model.*;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class TestGestionZones {

    public static void main(String[] args) {

        ParkingController controller =
                new ParkingController();

        Utilisateur agent = controller.connecter(
                "Baladiya", "55123456", "5678");

        Citoyen citoyen = controller.creerCompte(
                "Ali", "22123456",
                "1234", "123 TUN 4567");

        Utilisateur gestionnaire = controller.connecter(
                "Gestionnaire", "99123456", "abcd");

        System.out.println("=== TEST GESTION DES ZONES ===");

        // Test 1 : zones initiales

        System.out.println("Nombre de zones : "
                + controller.getZones().size());

        // Test 2 : ajout d'une zone

        Zone z = new Zone(
                "Rue de la Liberte",
                36.805, 10.185,
                false, null, null, "");

        controller.ajouterZone(agent, z);

        System.out.println("Ajout de la zone : "
                + controller.getZones().contains(z));

        // Test 3 : modification d'une zone

        controller.modifierZone(
                agent, z, true,
                LocalTime.of(8, 0),
                LocalTime.of(18, 0),
                "Travaux");

        System.out.println("Modification : "
                + z.isInterdit());

        System.out.println("Motif : "
                + z.getMotif());

        // Test 4 : verification du stationnement

        LocalDateTime arrivee =
                LocalDateTime.of(2026, 12, 12, 10, 0);

        System.out.println("Stationnement autorise : "
                + z.estAutorisee(arrivee, 60));

        // Test 5 : refus d'une zone en double

        try {

            controller.ajouterZone(agent, z);

            System.out.println("Doublon refuse : false");

        } catch (IllegalArgumentException e) {

            System.out.println("Doublon refuse : true");
        }

        // Test 6 : ajout interdit au citoyen

        try {

            controller.ajouterZone(citoyen,
                    new Zone("Rue Test",
                            36.810, 10.190,
                            false, null, null, ""));

            System.out.println("Ajout citoyen refuse : false");

        } catch (SecurityException e) {

            System.out.println("Ajout citoyen refuse : true");
        }

        // Test 7 : modification interdite au citoyen

        try {

            controller.modifierZone(
                    citoyen, z, false,
                    null, null, "");

            System.out.println(
                    "Modification citoyen refusee : false");

        } catch (SecurityException e) {

            System.out.println(
                    "Modification citoyen refusee : true");
        }

        // Test 8 : suppression interdite au gestionnaire

        try {

            controller.supprimerZone(gestionnaire, z);

            System.out.println(
                    "Suppression gestionnaire refusee : false");

        } catch (SecurityException e) {

            System.out.println(
                    "Suppression gestionnaire refusee : true");
        }

        // Test 9 : coordonnees invalides

        try {

            Zone invalide = new Zone(
                    "Rue invalide",
                    150, 200,
                    false, null, null, "");

            controller.ajouterZone(agent, invalide);

            System.out.println(
                    "Coordonnees invalides refusees : false");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Coordonnees invalides refusees : true");
        }

        // Test 10 : suppression par l'agent municipal

        controller.supprimerZone(agent, z);

        System.out.println("Suppression : "
                + !controller.getZones().contains(z));

        System.out.println("Nombre final de zones : "
                + controller.getZones().size());
    }
}