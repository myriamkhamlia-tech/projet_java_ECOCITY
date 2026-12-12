
package ecocity.model;

import java.io.Serializable;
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

    public boolean reserver(LocalDateTime heureFin) {
        if (etat != Etat.LIBRE || heureFin == null) {
            return false;
        }

        this.etat = Etat.RESERVEE;
        this.heureFin = heureFin;
        return true;
    }

    public boolean occuper() {
        if (etat != Etat.RESERVEE) {
            return false;
        }

        this.etat = Etat.OCCUPEE;
        return true;
    }

    public void liberer() {
        this.etat = Etat.LIBRE;
        this.heureFin = null;
    }

    @Override
    public String toString() {
        return "Place " + numero + " - " + etat;
    }
}

