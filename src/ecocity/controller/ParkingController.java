package ecocity.controller;

import ecocity.model.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.time.LocalTime;

public class ParkingController implements Serializable {

    private ArrayList<Utilisateur> utilisateurs;
    private ArrayList<Zone> zones;

    public ParkingController() {

        utilisateurs = new ArrayList<>();
        zones = new ArrayList<>();

        initialiserDonnees();
    }

    private void initialiserDonnees() {

        utilisateurs.add(new AgentMunicipal(
                "Ahmed", "55123456", "5678"));

        utilisateurs.add(new Gestionnaire(
                "Mohamed", "99123456", "abcd",
                "Parking Centre-ville"));

        // Zones de demonstration

        zones.add(new Zone(
                "Rue des Fleurs",
                36.803, 10.183,
                true,
                LocalTime.of(8, 0),
                LocalTime.of(18, 0),
                "Livraison"));

        zones.add(new Zone(
                "Rue du Jasmin",
                36.804, 10.184,
                false,
                null, null,
                ""));

        zones.add(new Zone(
                "Rue de Rome",
                36.799, 10.1795,
                true,
                LocalTime.of(22, 0),
                LocalTime.of(6, 0),
                "Restriction nocturne"));
    }

    // Recherche d'un utilisateur

    public Utilisateur rechercherUtilisateur(
            String telephone) {

        for (Utilisateur u : utilisateurs) {

            if (u.getTelephone().equals(telephone)) {

                return u;
            }
        }

        return null;
    }

    // Verification du numero de telephone

    private boolean telephoneValide(String telephone) {

        if (telephone == null
                || telephone.length() != 8) {

            return false;
        }

        for (int i = 0; i < telephone.length(); i++) {

            char chiffre = telephone.charAt(i);

            if (chiffre < '0' || chiffre > '9') {

                return false;
            }
        }

        return true;
    }

    // Creation du compte citoyen

    public Citoyen creerCompte(
            String nom,
            String telephone,
            String motDePasse,
            String matricule) {

        if (nom == null || nom.trim().equals("")) {

            throw new IllegalArgumentException(
                    "Nom obligatoire");
        }

        if (!telephoneValide(telephone)) {

            throw new IllegalArgumentException(
                    "Telephone invalide");
        }

        if (rechercherUtilisateur(telephone) != null) {

            throw new IllegalArgumentException(
                    "Telephone deja utilise");
        }

        if (motDePasse == null
                || motDePasse.length() < 4) {

            throw new IllegalArgumentException(
                    "Mot de passe trop court");
        }

        if (matricule == null
                || matricule.trim().equals("")) {

            throw new IllegalArgumentException(
                    "Matricule obligatoire");
        }

        Citoyen c = new Citoyen(
                nom, telephone,
                motDePasse, matricule);

        utilisateurs.add(c);

        return c;
    }

    // Connexion

    public Utilisateur connecter(
            String role,
            String telephone,
            String motDePasse) {

        Utilisateur u =
                rechercherUtilisateur(telephone);

        if (u != null) {

            if (u.getRole().equalsIgnoreCase(role)
                    && u.verifierMotDePasse(motDePasse)) {

                return u;
            }
        }

        return null;
    }

    // Recuperation des zones

    public ArrayList<Zone> getZones() {

        ArrayList<Zone> copie = new ArrayList<>();

        for (Zone z : zones) {

            copie.add(z);
        }

        return copie;
    }

    // Verification du role municipal

    private void verifierMunicipal(Utilisateur u) {

        if (!(u instanceof AgentMunicipal)) {

            throw new SecurityException(
                    "Acces non autorise");
        }

        if (rechercherUtilisateur(
                u.getTelephone()) != u) {

            throw new SecurityException(
                    "Utilisateur non reconnu");
        }
    }

    // Ajout d'une zone

    public void ajouterZone(
            Utilisateur u, Zone z) {

        verifierMunicipal(u);

        if (z == null) {

            throw new IllegalArgumentException(
                    "Zone invalide");
        }

        if (z.getNom() == null
                || z.getNom().trim().equals("")) {

            throw new IllegalArgumentException(
                    "Nom obligatoire");
        }

        double lat = z.getLatitude();
        double lon = z.getLongitude();

        if (!(lat >= -90 && lat <= 90
                && lon >= -180 && lon <= 180)) {

            throw new IllegalArgumentException(
                    "Coordonnees invalides");
        }

        for (Zone zone : zones) {

            if (zone.getNom().trim().equalsIgnoreCase(
                    z.getNom().trim())) {

                throw new IllegalArgumentException(
                        "Zone deja enregistree");
            }
        }

        zones.add(z);
    }

    // Modification des restrictions

    public void modifierZone(
            Utilisateur u,
            Zone z,
            boolean interdit,
            LocalTime debut,
            LocalTime fin,
            String motif) {

        verifierMunicipal(u);

        if (z == null || !zones.contains(z)) {

            throw new IllegalArgumentException(
                    "Zone introuvable");
        }

        z.modifier(interdit, debut, fin, motif);
    }

    // Suppression d'une zone

    public void supprimerZone(
            Utilisateur u, Zone z) {

        verifierMunicipal(u);

        if (z == null || !zones.contains(z)) {

            throw new IllegalArgumentException(
                    "Zone introuvable");
        }

        zones.remove(z);
    }
}