package ecocity.test;

import ecocity.model.Utilisateur;
import ecocity.model.Citoyen;
import ecocity.model.AgentMunicipal;
import ecocity.model.Gestionnaire;

import java.util.ArrayList;

public class TestUtilisateurs {

    public static void main(String[] args) {

        Citoyen c = new Citoyen(
                "Ali", "22123456",
                "1234", "123 TUN 4567");

        AgentMunicipal a = new AgentMunicipal(
                "Ahmed", "55123456", "5678");

        Gestionnaire g = new Gestionnaire(
                "Mohamed", "99123456",
                "abcd", "Parking Centre-ville");


 // test de l'heritage et du polymorphisme

        ArrayList<Utilisateur> utilisateurs =
                new ArrayList<Utilisateur>();

        utilisateurs.add(c);
        utilisateurs.add(a);
        utilisateurs.add(g);

        System.out.println("Test des utilisateurs");

        for (Utilisateur u : utilisateurs) {

            System.out.println("Nom : " + u.getNom());
            System.out.println("Telephone : " + u.getTelephone());
            System.out.println("Role : " + u.getRole());
          
        }


 // test du mot de passe

        System.out.println("Test du mot de passe");

        System.out.println(c.verifierMotDePasse("1234"));
        System.out.println(c.verifierMotDePasse("0000"));


 // test des attributs specifiques

        System.out.println("Test du citoyen");

        System.out.println(c.getMatricule());


        System.out.println("Test du gestionnaire");

        System.out.println(g.getParking());

    }

}
