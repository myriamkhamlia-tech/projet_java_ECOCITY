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

    public Parking(String nom, String adresse,
            double latitude, double longitude,
            int tarifHoraireMillimes) {

        if (nom == null || nom.isBlank()
                || adresse == null || adresse.isBlank()) {

            throw new IllegalArgumentException(
                    "Nom ou adresse invalide");
        }

        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || Math.abs(latitude) > 90
                || Math.abs(longitude) > 180) {

            throw new IllegalArgumentException(
                    "Coordonnees invalides");
        }

        this.nom = nom;
        this.adresse = adresse;
        this.latitude = latitude;
        this.longitude = longitude;

        setTarifHoraireMillimes(tarifHoraireMillimes);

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

        return new ArrayList<>(places);
    }

    public void ajouterPlace(Place place) {

        if (place == null) {

            throw new IllegalArgumentException(
                    "Place invalide");
        }

        for (Place p : places) {

            if (p.getNumero() == place.getNumero()) {

                throw new IllegalArgumentException(
                        "Numero deja utilise");
            }
        }

        places.add(place);
    }

    @Override
    public int compterLibres() {

        int nombre = 0;

        for (Place place : places) {

            if (place.estLibre()) {

                nombre++;
            }
        }

        return nombre;
    }

    public long calculerPrix(int dureeMinutes) {

        if (dureeMinutes <= 0
                || dureeMinutes > 1440) {

            throw new IllegalArgumentException(
                    "Duree invalide");
        }

        return ((long) tarifHoraireMillimes
                * dureeMinutes + 59) / 60;
    }

    public double calculerDistanceKm(
            double latitudeCitoyen,
            double longitudeCitoyen) {

        final double rayonTerre = 6371.0;

        double lat1 = Math.toRadians(latitude);

        double lat2 = Math.toRadians(latitudeCitoyen);

        double deltaLat = Math.toRadians(
                latitudeCitoyen - latitude);

        double deltaLon = Math.toRadians(
                longitudeCitoyen - longitude);

        double a =
                Math.sin(deltaLat / 2)
                * Math.sin(deltaLat / 2)
                + Math.cos(lat1)
                * Math.cos(lat2)
                * Math.sin(deltaLon / 2)
                * Math.sin(deltaLon / 2);

        a = Math.max(0, Math.min(1, a));

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a));

        return rayonTerre * c;
    }

    public void setTarifHoraireMillimes(
            int tarifHoraireMillimes) {

        if (tarifHoraireMillimes < 0) {

            throw new IllegalArgumentException(
                    "Tarif invalide");
        }

        this.tarifHoraireMillimes =
                tarifHoraireMillimes;
    }

    @Override
    public String toString() {

        return "Parking : " + nom
                + "\nAdresse : " + adresse
                + "\nTarif horaire : "
                + tarifHoraireMillimes
                + " millimes"
                + "\nPlaces disponibles : "
                + compterLibres();
    }
}