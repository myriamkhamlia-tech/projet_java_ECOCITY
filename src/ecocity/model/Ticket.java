
package ecocity.model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

public class Ticket implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;

    public Ticket(LocalDateTime dateDebut, LocalDateTime dateFin) {
        if (dateDebut == null || dateFin == null
                || !dateFin.isAfter(dateDebut)) {
            throw new IllegalArgumentException("Les dates du ticket sont invalides.");
        }

        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public long tempsRestant() {
        long secondes = Duration.between(
                LocalDateTime.now(), dateFin).getSeconds();

        return Math.max(0, secondes);
    }

    public boolean estExpire() {
        return !LocalDateTime.now().isBefore(dateFin);
    }
}
