package ecocity.test;

import java.util.ArrayList;
import ecocity.service.Geocodage;

public class TestGeocodage {

    public static void main(String[] args) {

        String adresse = Geocodage.rechercherRue(
                36.8008, 10.1815);

        System.out.println("Adresse retrouvee : " + adresse);

        ArrayList<Geocodage.Adresse> adresses =
                Geocodage.rechercherPositions("L'Aouina");

        System.out.println("Nombre de resultats : "
                + adresses.size());

        for (Geocodage.Adresse a : adresses) {

            System.out.println("Adresse : " + a.getNom());
            System.out.println("Latitude : " + a.getLatitude());
            System.out.println("Longitude : " + a.getLongitude());
        }
    }
}