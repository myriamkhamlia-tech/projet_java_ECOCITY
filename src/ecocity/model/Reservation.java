
package ecocity.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Reservation implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Etat {
        RESERVEE, ACTIVE, TERMINEE, ANNULEE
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

    public Reservation(int id, Citoyen citoyen, Parking parking,
                       Place place, LocalDateTime dateArrivee,
                       int dureeMinutes, Paiement paiement) {

        if (citoyen == null || parking == null || place == null
                || dateArrivee == null || paiement == null
                || dureeMinutes <= 0) {
            throw new IllegalArgumentException("Données de réservation invalides.");
        }

        this.id = id;
        this.citoyen = citoyen;
        this.parking = parking;
        this.place = place;
        this.dateArrivee = dateArrivee;
        this.dureeMinutes = dureeMinutes;
        this.paiement = paiement;
        this.prixMillimes = parking.calculerPrix(dureeMinutes);
        this.etat = Etat.RESERVEE;
        this.ticket = null;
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

    public long getPrixMillimes() {
        return prixMillimes;
    }

    public Etat getEtat() {
        return etat;
    }

    public Paiement getPaiement() {
        return paiement;
    }

    public boolean confirmerPaiement() {
        if (etat != Etat.RESERVEE) {
            return false;
        }

        if (!paiement.payer()) {
            return false;
        }

        if (!place.reserver(dateArrivee.plusMinutes(dureeMinutes))) {
            return false;
        }

        ticket = new Ticket(dateArrivee,
                dateArrivee.plusMinutes(dureeMinutes));

        return true;
    }

    public boolean enregistrerEntree() {
        if (etat != Etat.RESERVEE || ticket == null) {
            return false;
        }

        if (!place.occuper()) {
            return false;
        }

        etat = Etat.ACTIVE;
        return true;
    }

    public boolean enregistrerSortie() {
        if (etat != Etat.ACTIVE) {
            return false;
        }

        place.liberer();
        etat = Etat.TERMINEE;
        return true;
    }

    public boolean annuler() {
        if (etat != Etat.RESERVEE) {
            return false;
        }

        if (ticket != null) {
            place.liberer();
        }

        etat = Etat.ANNULEE;
        return true;
    }
}
