
package ecocity.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Parking implements Disponible, Serializable {

    private static final long serialVersionUID = 1L;

    private String nom;
    private String adresse;
    private double latitude;
    private double longitude;
    private int tarifHoraireMillimes;
    private List<Place> places;

    public Parking(String nom, String adresse, double latitude,
                   double longitude, int tarifHoraireMillimes) {

        this.nom = nom;
        this.adresse = adresse;
        this.latitude = latitude;
        this.longitude = longitude;
        this.tarifHoraireMillimes = tarifHoraireMillimes;
        this.places = new ArrayList<>();
    }

    public String getNom() {
        return nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public int getTarifHoraireMillimes() {
        return tarifHoraireMillimes;
    }

    public List<Place> getPlaces() {
        return places;
    }

    public void ajouterPlace(Place place) {
        if (place != null) {
            places.add(place);
        }
    }

    @Override
    public int compterLibres() {
        int nombre = 0;

        for (Place place : places) {
            if (place.getEtat() == Place.Etat.LIBRE) {
                nombre++;
            }
        }

        return nombre;
    }

    public long calculerPrix(int dureeMinutes) {
        if (dureeMinutes < 0) {
            throw new IllegalArgumentException(
                "La durée ne peut pas être négative."
            );
        }

        return ((long) tarifHoraireMillimes * dureeMinutes + 59) / 60;
    }

    public double calculerDistanceKm(double latitudeCitoyen,
                                     double longitudeCitoyen) {

        final double rayonTerre = 6371.0;

        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(latitudeCitoyen);

        double deltaLat = Math.toRadians(latitudeCitoyen - latitude);
        double deltaLon = Math.toRadians(longitudeCitoyen - longitude);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return rayonTerre * c;
    }

    public void setTarifHoraireMillimes(int tarifHoraireMillimes) {
        if (tarifHoraireMillimes < 0) {
            throw new IllegalArgumentException(
                "Le tarif ne peut pas être négatif."
            );
        }

        this.tarifHoraireMillimes = tarifHoraireMillimes;
    }

    @Override
    public String toString() {
        return "Parking : " + nom
                + "\nAdresse : " + adresse
                + "\nTarif horaire : " + tarifHoraireMillimes
                + " millimes"
                + "\nPlaces disponibles : " + compterLibres();
    }
}
