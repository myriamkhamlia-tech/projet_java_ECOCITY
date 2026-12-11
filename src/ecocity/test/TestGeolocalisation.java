package ecocity.test;

import ecocity.service.Geolocalisation;

import java.awt.Desktop;
import java.net.URI;
import java.util.concurrent.TimeUnit;

public class TestGeolocalisation {

    public static void main(String[] args) {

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

                System.out.println(
                        "Utiliser la saisie manuelle");

            } else if (!p.adresse.isBlank()) {

                System.out.println(
                        "Adresse : " + p.adresse);

            } else {

                System.out.println(
                        "Adresse non disponible");

                System.out.println(
                        "Utiliser la saisie manuelle");
            }

        } catch (Exception e) {

            Throwable cause =
                    e.getCause() == null
                    ? e
                    : e.getCause();

            System.out.println(
                    "Localisation indisponible : "
                    + cause.getMessage());

            System.out.println(
                    "Utiliser la saisie manuelle");
        }
    }
}