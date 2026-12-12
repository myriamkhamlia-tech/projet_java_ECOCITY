package ecocity.model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

public class Place implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Etat {
        LIBRE,
        RESERVEE,
        OCCUPEE
    }

    private int numero;
    private Etat etat;
    private LocalDateTime heureFin;

    public Place(int numero) {

        if (numero <= 0) {

            throw new IllegalArgumentException(
                    "Numero invalide");
        }

        this.numero = numero;
        this.etat = Etat.LIBRE;
        this.heureFin = null;
    }

    public int getNumero() {

        return numero;
    }

    public Etat getEtat() {

        return etat;
    }

    public LocalDateTime getHeureFin() {

        return heureFin;
    }

    public boolean estLibre() {

        return etat == Etat.LIBRE;
    }

    public boolean reserver(LocalDateTime heureFin) {

        if (!estLibre() || heureFin == null) {

            return false;
        }

        this.etat = Etat.RESERVEE;
        this.heureFin = heureFin;

        return true;
    }

    public boolean occuper(LocalDateTime heureFin) {

        if (etat != Etat.RESERVEE
                || heureFin == null) {

            return false;
        }

        this.etat = Etat.OCCUPEE;
        this.heureFin = heureFin;

        return true;
    }

    // Compatibilite avec le test precedent

    public boolean occuper() {

        return occuper(heureFin);
    }

    // Entree sans reservation

    public boolean occuperDirectement(
            LocalDateTime heureFin) {

        if (!estLibre()) {

            return false;
        }

        this.etat = Etat.OCCUPEE;
        this.heureFin = heureFin;

        return true;
    }

    // Calcul du temps restant en secondes

    public long tempsRestant() {

        if (etat != Etat.OCCUPEE
                || heureFin == null) {

            return -1;
        }

        long secondes = Duration.between(
                LocalDateTime.now(),
                heureFin).getSeconds();

        return Math.max(0, secondes);
    }

    public void liberer() {

        etat = Etat.LIBRE;
        heureFin = null;
    }

    @Override
    public String toString() {

        return "Place " + numero + " - " + etat;
    }
}