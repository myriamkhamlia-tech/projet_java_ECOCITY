package ecocity.controller;

import ecocity.model.*;
import ecocity.service.IGestionParking;
import java.io.Serializable;
import java.util.ArrayList;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class ParkingController implements IGestionParking, Serializable {

    private ArrayList<Utilisateur> utilisateurs;
    private ArrayList<Zone> zones;
    private ArrayList<Parking> parkings;
    private ArrayList<Reservation> reservations;

    public ParkingController() {
        utilisateurs = new ArrayList<>();
        zones = new ArrayList<>();
        parkings = new ArrayList<>();
        reservations = new ArrayList<>();
        initialiserDonnees();
    }

    private void initialiserDonnees() {
        utilisateurs.add(new AgentMunicipal(
                "Ahmed", "55123456", "5678"));
        utilisateurs.add(new Gestionnaire(
                "Mohamed", "99123456", "abcd",
                "Parking Centre-ville"));
        utilisateurs.add(new Gestionnaire(
                "Youssef", "99123457", "abcd",
                "Parking Republique"));

        // Donnees fictives de demonstration
        zones.add(new Zone("Rue des Fleurs", 36.803, 10.183,
                true, LocalTime.of(8, 0), LocalTime.of(18, 0),
                "Livraison"));
        zones.add(new Zone("Rue du Jasmin", 36.804, 10.184,
                false, null, null, ""));
        zones.add(new Zone("Rue de Rome", 36.799, 10.1795,
                true, LocalTime.of(22, 0), LocalTime.of(6, 0),
                "Restriction nocturne"));

        Parking p1 = new Parking("Parking Centre-ville",
                "Tunis (demo)", 36.802, 10.182, 2000);
        Parking p2 = new Parking("Parking Republique",
                "Tunis (demo)", 36.806, 10.185, 1500);
        for (int i = 1; i <= 8; i++) {
            p1.ajouterPlace(new Place(i));
            p2.ajouterPlace(new Place(i));
        }
        LocalDateTime maintenant = LocalDateTime.now();
        p1.getPlaces().get(0).occuperDirectement(
                maintenant.plusMinutes(45));
        p1.getPlaces().get(1).occuperDirectement(
                maintenant.plusMinutes(6));
        p1.getPlaces().get(4).occuperDirectement(
                maintenant.plusMinutes(25));
        p1.getPlaces().get(7).occuperDirectement(
                maintenant.plusMinutes(3));
        p2.getPlaces().get(0).occuperDirectement(
                maintenant.plusMinutes(15));
        p2.getPlaces().get(3).occuperDirectement(null);
        parkings.add(p1);
        parkings.add(p2);
    }

    // Utilisateurs et authentification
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
            char chiffre = telephone.charAt(i);
            if (chiffre < '0' || chiffre > '9') {
                return false;
            }
        }
        return true;
    }

    public Citoyen creerCompte(String nom, String telephone,
            String motDePasse, String matricule) {
        if (nom == null || nom.trim().equals("")) {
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
        if (matricule == null || matricule.trim().equals("")) {
            throw new IllegalArgumentException("Matricule obligatoire");
        }
        Citoyen c = new Citoyen(nom, telephone, motDePasse, matricule);
        utilisateurs.add(c);
        return c;
    }

    public Utilisateur connecter(String role, String telephone,
            String motDePasse) {
        Utilisateur u = rechercherUtilisateur(telephone);
        if (u != null) {
            if (u.getRole().equalsIgnoreCase(role)
                    && u.verifierMotDePasse(motDePasse)) {
                return u;
            }
        }
        return null;
    }

    // Gestion des zones municipales
    public ArrayList<Zone> getZones() {
        ArrayList<Zone> copie = new ArrayList<>();
        for (Zone z : zones) {
            copie.add(z);
        }
        return copie;
    }

    private void verifierUtilisateur(Utilisateur u) {
        if (u == null || rechercherUtilisateur(u.getTelephone()) != u) {
            throw new SecurityException("Utilisateur non reconnu");
        }
    }

    private void verifierMunicipal(Utilisateur u) {
        if (!(u instanceof AgentMunicipal)) {
            throw new SecurityException("Acces non autorise");
        }
        verifierUtilisateur(u);
    }

    private void verifierCoordonnees(double lat, double lon) {
        if (!(lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180)) {
            throw new IllegalArgumentException("Coordonnees invalides");
        }
    }

    public void ajouterZone(Utilisateur u, Zone z) {
        verifierMunicipal(u);
        if (z == null) {
            throw new IllegalArgumentException("Zone invalide");
        }
        if (z.getNom() == null || z.getNom().trim().equals("")) {
            throw new IllegalArgumentException("Nom obligatoire");
        }
        verifierCoordonnees(z.getLatitude(), z.getLongitude());
        for (Zone zone : zones) {
            if (zone.getNom().trim().equalsIgnoreCase(z.getNom().trim())) {
                throw new IllegalArgumentException("Zone deja enregistree");
            }
        }
        zones.add(z);
    }

    public void modifierZone(Utilisateur u, Zone z, boolean interdit,
            LocalTime debut, LocalTime fin, String motif) {
        verifierMunicipal(u);
        if (z == null || !zones.contains(z)) {
            throw new IllegalArgumentException("Zone introuvable");
        }
        z.modifier(interdit, debut, fin, motif);
    }

    public void supprimerZone(Utilisateur u, Zone z) {
        verifierMunicipal(u);
        if (z == null || !zones.contains(z)) {
            throw new IllegalArgumentException("Zone introuvable");
        }
        zones.remove(z);
    }

    // Recherche des parkings : tri par distance croissante
    @Override
    public ArrayList<Parking> getParkings() {
        ArrayList<Parking> copie = new ArrayList<>();
        for (Parking p : parkings) {
            copie.add(p);
        }
        return copie;
    }

    @Override
    public ArrayList<Parking> chercher(double lat, double lon) {
        verifierCoordonnees(lat, lon);
        ArrayList<Parking> resultat = getParkings();
        for (int i = 0; i < resultat.size() - 1; i++) {
            for (int j = i + 1; j < resultat.size(); j++) {
                if (resultat.get(j).calculerDistanceKm(lat, lon)
                        < resultat.get(i).calculerDistanceKm(lat, lon)) {
                    Parking temporaire = resultat.get(i);
                    resultat.set(i, resultat.get(j));
                    resultat.set(j, temporaire);
                }
            }
        }
        return resultat;
    }

    private void verifierParking(Parking p) {
        if (p == null || !parkings.contains(p)) {
            throw new IllegalArgumentException("Parking inconnu");
        }
    }

    private void verifierGestionnaire(Utilisateur u, Parking p) {
        verifierUtilisateur(u);
        verifierParking(p);
        if (!(u instanceof Gestionnaire)) {
            throw new SecurityException("Acces non autorise");
        }
        Gestionnaire g = (Gestionnaire) u;
        if (!p.getNom().equals(g.getParking())) {
            throw new SecurityException("Parking non autorise");
        }
    }

    private Citoyen verifierCitoyen(Utilisateur u) {
        verifierUtilisateur(u);
        if (!(u instanceof Citoyen)) {
            throw new SecurityException("Acces reserve au citoyen");
        }
        return (Citoyen) u;
    }

    public Parking parkingGestionnaire(Utilisateur u) {
        verifierUtilisateur(u);
        if (!(u instanceof Gestionnaire)) {
            throw new SecurityException("Acces non autorise");
        }
        Gestionnaire g = (Gestionnaire) u;
        for (Parking p : parkings) {
            if (p.getNom().equals(g.getParking())) {
                return p;
            }
        }
        throw new IllegalArgumentException("Parking inconnu");
    }

    @Override
    public void modifierTarif(Utilisateur u, Parking p, int tarif) {
        verifierGestionnaire(u, p);
        p.setTarifHoraireMillimes(tarif);
    }

    // Reservations et paiements
    private boolean estEnCours(Reservation r) {
        return r.getEtat() == Reservation.Etat.RESERVEE
                || r.getEtat() == Reservation.Etat.ACTIVE;
    }

    public Reservation ticket(Citoyen c) {
        verifierCitoyen(c);
        for (Reservation r : reservations) {
            if (r.getCitoyen() == c && estEnCours(r)) {
                return r;
            }
        }
        return null;
    }

    @Override
    public Reservation reserver(Utilisateur u, Parking p, Place place,
            LocalDateTime arrivee, int duree, Paiement paiement) {
        Citoyen c = verifierCitoyen(u);
        verifierParking(p);
        if (place == null || !p.getPlaces().contains(place)
                || !place.estLibre()) {
            throw new IllegalArgumentException("Place indisponible");
        }
        if (ticket(c) != null) {
            throw new IllegalArgumentException("Reservation deja en cours");
        }
        LocalDateTime minute = LocalDateTime.now().withSecond(0).withNano(0);
        if (arrivee == null || arrivee.isBefore(minute)) {
            throw new IllegalArgumentException("Date d'arrivee invalide");
        }
        if (duree <= 0 || duree > 1440) {
            throw new IllegalArgumentException("Duree invalide");
        }
        // Un moyen de paiement neuf pour chaque reservation.
        Paiement mode;
        if (paiement instanceof Carte) {
            mode = new Carte();
        } else if (paiement instanceof Guichet) {
            mode = new Guichet();
        } else {
            throw new IllegalArgumentException("Paiement invalide");
        }
        Reservation r = new Reservation(reservations.size() + 1,
                c, p, place, arrivee, duree, mode);
        if (mode instanceof Carte) {
            r.confirmerPaiement();
        }
        reservations.add(r);
        return r;
    }

    // Historique du citoyen
    public ArrayList<Reservation> reservations(Utilisateur u) {
        Citoyen c = verifierCitoyen(u);
        ArrayList<Reservation> resultat = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getCitoyen() == c) {
                resultat.add(r);
            }
        }
        return resultat;
    }

    // Historique du gestionnaire (son parking uniquement)
    public ArrayList<Reservation> reservations(Utilisateur u, Parking p) {
        verifierGestionnaire(u, p);
        ArrayList<Reservation> resultat = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getParking() == p) {
                resultat.add(r);
            }
        }
        return resultat;
    }

    private void verifierReservation(Reservation r) {
        if (r == null || !reservations.contains(r)) {
            throw new IllegalArgumentException("Reservation inconnue");
        }
    }

    public void payer(Utilisateur u, Reservation r) {
        verifierReservation(r);
        verifierGestionnaire(u, r.getParking());
        if (r.getEtat() != Reservation.Etat.RESERVEE) {
            throw new IllegalArgumentException("Paiement impossible");
        }
        if (r.isPayee()) {
            return;
        }
        if (r.getPaiement() instanceof Guichet) {
            Guichet g = (Guichet) r.getPaiement();
            g.confirmerPaiement();
        }
        if (!r.confirmerPaiement()) {
            throw new IllegalArgumentException("Paiement non confirme");
        }
    }

    public void entrer(Utilisateur u, Reservation r) {
        verifierReservation(r);
        verifierGestionnaire(u, r.getParking());
        if (!r.enregistrerEntree()) {
            throw new IllegalArgumentException(
                    "Entree impossible : verifier paiement, heure et etat");
        }
    }

    public void sortir(Utilisateur u, Reservation r) {
        verifierReservation(r);
        verifierGestionnaire(u, r.getParking());
        if (!r.enregistrerSortie()) {
            throw new IllegalArgumentException("Sortie impossible");
        }
    }

    public void annuler(Utilisateur u, Reservation r) {
        Citoyen c = verifierCitoyen(u);
        verifierReservation(r);
        if (r.getCitoyen() != c) {
            throw new SecurityException("Reservation non autorisee");
        }
        if (!r.annuler()) {
            throw new IllegalArgumentException("Annulation impossible");
        }
    }

    // Entree ou sortie des voitures sans reservation
    public void passage(Utilisateur u, Parking p, Place place) {
        passage(u, p, place, 0);
    }

    public void passage(Utilisateur u, Parking p, Place place, int duree) {
        verifierGestionnaire(u, p);
        if (place == null || !p.getPlaces().contains(place)) {
            throw new IllegalArgumentException("Place inconnue");
        }
        for (Reservation r : reservations) {
            if (r.getPlace() == place && estEnCours(r)) {
                throw new IllegalArgumentException("Passer par la reservation");
            }
        }
        if (place.estLibre()) {
            if (duree < 0 || duree > 1440) {
                throw new IllegalArgumentException("Duree invalide");
            }
            LocalDateTime fin = null;
            if (duree > 0) {
                fin = LocalDateTime.now().plusMinutes(duree);
            }
            place.occuperDirectement(fin);
        } else if (place.getEtat() == Place.Etat.OCCUPEE) {
            place.liberer();
        } else {
            throw new IllegalArgumentException("Place reservee");
        }
    }
}
