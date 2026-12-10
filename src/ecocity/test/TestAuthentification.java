package ecocity.test;

import ecocity.controller.ParkingController;
import ecocity.model.Citoyen;
import ecocity.model.Utilisateur;

public class TestAuthentification {

    public static void main(String[] args) {

        ParkingController controller = new ParkingController();

// test de creation d'un compte citoyen

        Citoyen c = controller.creerCompte(
                "Ali", "22123456", "1234", "123 TUN 4567");

        System.out.println("Compte cree : " + c.getNom());

// test de connexion correcte

        Utilisateur u = controller.connecter(
                "Citoyen", "22123456", "1234");

        System.out.println("Connexion correcte : " + (u != null));

 // test avec un mot de passe incorrect

        u = controller.connecter(
                "Citoyen", "22123456", "0000");

        System.out.println("Mot de passe incorrect refuse : "
                + (u == null));

 // test avec un role incorrect

        u = controller.connecter(
                "Baladiya", "22123456", "1234");

        System.out.println("Role incorrect refuse : " + (u == null));

// test de connexion agent municipal

        u = controller.connecter(
                "Baladiya", "55123456", "5678");

        System.out.println("Connexion agent municipal : "
                + (u != null));

// test de connexion gestionnaire

        u = controller.connecter(
                "Gestionnaire", "99123456", "abcd");

        System.out.println("Connexion gestionnaire : "
                + (u != null));

 // test de numero deja utilise

        try {
            controller.creerCompte(
                    "Sami", "22123456", "5678", "200 TUN 1234");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

// test de numero invalide

        try {
            controller.creerCompte(
                    "Sami", "123", "5678", "200 TUN 1234");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}