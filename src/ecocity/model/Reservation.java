package ecocity.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Reservation implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Etat {
        RESERVEE,
        ACTIVE,
        TERMINEE,
        ANNULEE
    }

    private int id;
    private Citoyen citoyen;
    private Parking parking;
    private Place place;
    private Ticket ticket;
    private LocalDateTime dateArrivee;
    private int dureeMinutes;
    private long prixMillimes;
    private Paiement paiement;
    private Etat etat;
    private boolean payee;

    public Reservation(int id, Citoyen citoyen,
            Parking parking, Place place,
            LocalDateTime dateArrivee,
            int dureeMinutes, Paiement paiement) {

        if (citoyen == null
                || parking == null
                || place == null
                || dateArrivee == null
                || paiement == null
                || dureeMinutes <= 0
                || dureeMinutes > 1440) {

            throw new IllegalArgumentException(
                    "Reservation invalide");
        }

        if (!parking.getPlaces().contains(place)) {

            throw new IllegalArgumentException(
                    "Place hors du parking");
        }

        if (!place.reserver(
                dateArrivee.plusMinutes(dureeMinutes))) {

            throw new IllegalArgumentException(
                    "Place indisponible");
        }

        this.id = id;
        this.citoyen = citoyen;
        this.parking = parking;
        this.place = place;
        this.dateArrivee = dateArrivee;
        this.dureeMinutes = dureeMinutes;
        this.paiement = paiement;

        this.prixMillimes =
                parking.calculerPrix(dureeMinutes);

        this.etat = Etat.RESERVEE;
        this.ticket = null;
        this.payee = false;
    }

    public int getId() {

        return id;
    }

    public Citoyen getCitoyen() {

        return citoyen;
    }

    public Parking getParking() {

        return parking;
    }

    public Place getPlace() {

        return place;
    }

    public Ticket getTicket() {

        return ticket;
    }

    public LocalDateTime getDateArrivee() {

        return dateArrivee;
    }

    public int getDureeMinutes() {

        return dureeMinutes;
    }

    public long getPrixMillimes() {

        return prixMillimes;
    }

    public Etat getEtat() {

        return etat;
    }

    public Paiement getPaiement() {

        return paiement;
    }

    public boolean isPayee() {

        return payee;
    }

    // Confirmation du paiement

    public boolean confirmerPaiement() {

        if (etat != Etat.RESERVEE) {

            return false;
        }

        if (payee) {

            return true;
        }

        payee = paiement.payer();

        return payee;
    }

    // Enregistrement de l'entree reelle

    public boolean enregistrerEntree() {

        return enregistrerEntree(LocalDateTime.now());
    }

    public boolean enregistrerEntree(
            LocalDateTime maintenant) {

        if (etat != Etat.RESERVEE
                || !payee
                || maintenant == null
                || maintenant.isBefore(dateArrivee)) {

            return false;
        }

        LocalDateTime fin =
                maintenant.plusMinutes(dureeMinutes);

        if (!place.occuper(fin)) {

            return false;
        }

        ticket = new Ticket(maintenant, fin);

        etat = Etat.ACTIVE;

        return true;
    }

    // Enregistrement de la sortie

    public boolean enregistrerSortie() {

        if (etat != Etat.ACTIVE) {

            return false;
        }

        place.liberer();

        etat = Etat.TERMINEE;

        return true;
    }

    // Annulation avant l'entree

    public boolean annuler() {

        if (etat != Etat.RESERVEE) {

            return false;
        }

        place.liberer();

        etat = Etat.ANNULEE;

        return true;
    }
}