package ecocity.test;

import ecocity.controller.ParkingController;
import ecocity.model.*;
import ecocity.service.Sauvegarde;
import ecocity.service.RechercheZone;

import java.io.File;
import java.io.IOException;
import java.time.LocalTime;

public class TestSauvegardeZones {

    public static void main(String[] args) {

        File fichier = new File("test_zones.dat");

        try {

            ParkingController controller =
                    new ParkingController();

            Utilisateur agent = controller.connecter(
                    "Baladiya", "55123456", "5678");

            // Ajout d'une zone

            Zone z = new Zone(
                    "Rue Test",
                    36.805, 10.185,
                    false, null, null, "");

            controller.ajouterZone(agent, z);

            // Modification de la zone

            controller.modifierZone(
                    agent, z, true,
                    LocalTime.of(9, 0),
                    LocalTime.of(17, 0),
                    "Travaux");

            // Suppression d'une zone existante

            Zone ancienne = RechercheZone.parAdresse(
                    controller.getZones(),
                    "Rue du Jasmin");

            controller.supprimerZone(agent, ancienne);

            // Sauvegarde des donnees

            Sauvegarde.enregistrer(controller, fichier);

            System.out.println("Fichier cree : "
                    + fichier.exists());

            // Chargement des donnees

            ParkingController nouveau =
                    Sauvegarde.charger(fichier);

            Zone zone = RechercheZone.parAdresse(
                    nouveau.getZones(),
                    "Rue Test");

            System.out.println("Zone retrouvee : "
                    + (zone != null));

            if (zone != null) {

                System.out.println("Nom : "
                        + zone.getNom());

                System.out.println("Interdiction conservee : "
                        + zone.isInterdit());

                System.out.println("Debut : "
                        + zone.getDebut());

                System.out.println("Fin : "
                        + zone.getFin());

                System.out.println("Motif : "
                        + zone.getMotif());
            }

            Zone supprimee = RechercheZone.parAdresse(
                    nouveau.getZones(),
                    "Rue du Jasmin");

            System.out.println("Suppression conservee : "
                    + (supprimee == null));

            System.out.println("Nombre de zones : "
                    + nouveau.getZones().size());

            // Verification du compte municipal

            Utilisateur agentRetrouve = nouveau.connecter(
                    "Baladiya", "55123456", "5678");

            System.out.println("Compte municipal conserve : "
                    + (agentRetrouve != null));

        } catch (IOException | ClassNotFoundException e) {

            System.out.println("Erreur de sauvegarde : "
                    + e.getMessage());

        } finally {

            if (fichier.exists()) {

                fichier.delete();
            }
        }
    }
}