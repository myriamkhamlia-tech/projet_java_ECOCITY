package ecocity.model;

import java.io.Serializable;
import java.time.*;
public class Zone implements Serializable {
    private final String nom;
    private final double latitude;
    private final double longitude;
    private boolean interdit;
    private LocalTime debut;
    private LocalTime fin;
    private String motif;
	public Zone(String nom, double latitude, double longitude, boolean interdit, LocalTime debut, LocalTime fin,
			String motif) {
		super();
		this.nom = nom;
		this.latitude = latitude;
		this.longitude = longitude;
        modifier(interdit, debut, fin, motif);

		
	}
	public String getNom() {
        return nom;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public boolean isInterdit() {
        return interdit;
    }

    public LocalTime getDebut() {
        return debut;
    }

    public LocalTime getFin() {
        return fin;
    }

    public String getMotif() {
        return motif;
    }

    public void modifier(boolean interdit, LocalTime debut,
            LocalTime fin, String motif) {

        if (interdit && (debut == null || fin == null)) {
            throw new IllegalArgumentException(
                    "Horaires obligatoires"
            );
        }

        this.interdit = interdit;
        this.debut = debut;
        this.fin = fin;
        this.motif = motif;
    }
    // Controle de tout le creneau, y compris une interdiction qui traverse minuit.

    public boolean estAutorisee(LocalDateTime arrivee, int minutes) {
        if (minutes<=0) {
            throw new IllegalArgumentException("Duree invalide");
        }
        if (!interdit) {
            return true;
        }
        LocalDateTime sortie = arrivee.plusMinutes(minutes);
        // Commencer la veille pour couvrir les interdictions aprÃ¨s minuit.
        LocalDate jour = arrivee.toLocalDate().minusDays(1);
        while (!jour.isAfter(sortie.toLocalDate())) {
            LocalDateTime debutInterdiction = jour.atTime(debut);
            LocalDateTime finInterdiction = jour.atTime(fin);

            if (!finInterdiction.isAfter(debutInterdiction)) {
                finInterdiction = finInterdiction.plusDays(1);
            }
            if (arrivee.isBefore(finInterdiction) && sortie.isAfter(debutInterdiction)) {
                return false;
            }
            jour = jour.plusDays(1);
        }
        return true;
    }

    @Override
    public String toString() {
        return nom;
    }
}
	
    
    