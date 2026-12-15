package ecocity.test;

import ecocity.service.Geolocalisation;

import java.awt.Desktop;
import java.net.URI;
import java.util.concurrent.TimeUnit;

public class TestGeolocalisation {

    public static void main(String[] args) {

        String cle = System.getenv("LOCATIONIQ_API_KEY");

        System.out.println(
                "Cle API disponible : "
                + (cle != null && !cle.isBlank()));

        try {

            Geolocalisation.Position p =
                    Geolocalisation.localiser(url -> {

                        try {

                            Desktop.getDesktop().browse(
                                    URI.create(url));

                        } catch (Exception e) {

                            throw new IllegalStateException(
                                    "Navigateur indisponible", e);
                        }

                    }).get(120, TimeUnit.SECONDS);

            System.out.println(
                    "Localisation recue avec succes");

            System.out.println(
                    "Latitude : " + p.latitude);

            System.out.println(
                    "Longitude : " + p.longitude);

            System.out.println(
                    "Precision : " + p.precision + " m");

            if (p.precision > 500) {

                System.out.println(
                        "Position trop imprecise");

            } else if (p.adresse.isBlank()) {

                System.out.println(
                        "Adresse non disponible");

            } else {

                System.out.println(
                        "Adresse : " + p.adresse);

                if (p.precision > 50) {

                    System.out.println(
                            "Adresse approximative a confirmer");
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            System.out.println(
                    "Utiliser la saisie manuelle");
        }
    }
}