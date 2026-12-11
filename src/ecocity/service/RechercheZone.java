package ecocity.service;

import ecocity.model.Zone;
import java.util.ArrayList;

public class RechercheZone {
    public static Zone parAdresse(ArrayList<Zone> zones, String adresse) {
        for (Zone z : zones) {
            if (z.getNom().equalsIgnoreCase(adresse.trim())) {
                return z;
            }
        }
        return null;
    }

    // Association indicative à un repére de démonstration (50 métres environ).
    public static Zone parCoordonnees(ArrayList<Zone> zones, double lat, double lon) {
        Zone proche = null;
        double minimum = 0.05;
        for (Zone z : zones) {
            double x = (lat - z.getLatitude()) * 111;
            double y = (lon - z.getLongitude()) * 111 * Math.cos(Math.toRadians(lat));
            double distance = Math.sqrt(x * x + y * y);
            if (distance <= minimum) {
                minimum = distance;
                proche = z;
            }
        }
        return proche;
    }
}
