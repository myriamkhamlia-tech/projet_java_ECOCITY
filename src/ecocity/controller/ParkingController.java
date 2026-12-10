package ecocity.controller;

import java.io.Serializable;
import java.util.ArrayList;

import ecocity.model.Utilisateur;
import ecocity.model.Citoyen;
import ecocity.model.AgentMunicipal;
import ecocity.model.Gestionnaire;

public class ParkingController implements Serializable {

    private ArrayList<Utilisateur> utilisateurs;

    public ParkingController() {
        utilisateurs = new ArrayList<Utilisateur>();
        initialiserDonnees();
    }

    private void initialiserDonnees() {

        utilisateurs.add(new AgentMunicipal(
                "Ahmed", "55123456", "5678"));

        utilisateurs.add(new Gestionnaire(
                "Mohamed", "99123456", "abcd",
                "Parking Centre-ville"));
    }

    public Utilisateur rechercherUtilisateur(String telephone) {

        for (Utilisateur u : utilisateurs) {
            if (u.getTelephone().equals(telephone)) {
                return u;
            }
        }

        return null;
    }

    private boolean telephoneValide(String telephone) {

        if (telephone == null || telephone.length() != 8) {
            return false;
        }

        for (int i = 0; i < telephone.length(); i++) {
            if (!Character.isDigit(telephone.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    public Citoyen creerCompte(String nom, String telephone,
            String motDePasse, String matricule) {

        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Nom obligatoire");
        }

        if (!telephoneValide(telephone)) {
            throw new IllegalArgumentException("Telephone invalide");
        }

        if (rechercherUtilisateur(telephone) != null) {
            throw new IllegalArgumentException("Telephone deja utilise");
        }

        if (motDePasse == null || motDePasse.length() < 4) {
            throw new IllegalArgumentException("Mot de passe trop court");
        }

        if (matricule == null || matricule.trim().isEmpty()) {
            throw new IllegalArgumentException("Matricule obligatoire");
        }

        Citoyen citoyen = new Citoyen(
                nom, telephone, motDePasse, matricule);

        utilisateurs.add(citoyen);

        return citoyen;
    }

    public Utilisateur connecter(String role, String telephone,
            String motDePasse) {

        Utilisateur u = rechercherUtilisateur(telephone);

        if (u != null
                && u.getRole().equalsIgnoreCase(role)
                && u.verifierMotDePasse(motDePasse)) {

            return u;
        }

        return null;
    }
}
