package ecocity.test;

import java.io.File;
import java.io.IOException;

import ecocity.controller.ParkingController;
import ecocity.model.Utilisateur;
import ecocity.service.Sauvegarde;

public class TestSauvegarde {

    public static void main(String[] args) {

        try {

// creation du controller

            ParkingController controller =
                    new ParkingController();


// creation d'un compte citoyen

            controller.creerCompte(
                    "Ali", "22123456", "1234",
                    "123 TUN 4567"
            );

            System.out.println("Compte cree");


 // creation du fichier de test

            File fichier = new File("test_sauvegarde.dat");


 // sauvegarde des donnees

            Sauvegarde.enregistrer(controller, fichier);

            System.out.println("Sauvegarde reussie : "
                    + fichier.exists());


// recuperation des donnees

            ParkingController nouveauController =
                    Sauvegarde.charger(fichier);

            System.out.println("Chargement reussi");


// verification du compte sauvegarde

            Utilisateur u = nouveauController.connecter(
                    "Citoyen", "22123456", "1234"
            );

            System.out.println("Compte recupere : "
                    + (u != null));

            if (u != null) {

                System.out.println("Nom : " + u.getNom());
            }


 // suppression du fichier de test

            fichier.delete();

        } catch (IOException | ClassNotFoundException e) {

            System.out.println("Erreur : " + e.getMessage());
        }
    }
}