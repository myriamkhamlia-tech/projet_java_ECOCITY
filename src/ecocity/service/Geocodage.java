package ecocity.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;

public class Geocodage {

    // Adresse et ses coordonnees

    public static class Adresse {

        private String nom;
        private double latitude;
        private double longitude;

        public Adresse(String nom, double latitude,
                double longitude) {

            this.nom = nom;
            this.latitude = latitude;
            this.longitude = longitude;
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
    }

    // Communication avec LocationIQ

    private static Document envoyerRequete(String requete) {

        String cle = System.getenv("LOCATIONIQ_API_KEY");

        if (cle == null || cle.isBlank()) {

            System.out.println("Cle API non configuree");
            return null;
        }

        try {

            String url =
                    "https://eu1.locationiq.com/v1/"
                    + requete
                    + "&key="
                    + URLEncoder.encode(
                            cle, StandardCharsets.UTF_8);

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            HttpRequest demande = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<byte[]> reponse = client.send(
                    demande,
                    HttpResponse.BodyHandlers.ofByteArray());

            System.out.println(
                    "Code HTTP : " + reponse.statusCode());

            if (reponse.statusCode() != 200) {

                return null;
            }

            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl",
                    true);

            factory.setAttribute(
                    XMLConstants.ACCESS_EXTERNAL_DTD, "");

            factory.setAttribute(
                    XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            factory.setExpandEntityReferences(false);

            Document document =
                    factory.newDocumentBuilder().parse(
                            new ByteArrayInputStream(
                                    reponse.body()));

            return document;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            return null;

        } catch (Exception e) {

            System.out.println(
                    "Erreur de communication avec LocationIQ");

            return null;
        }
    }

    // Recherche du nom de rue

    public static String rechercherRue(
            double latitude, double longitude) {

        String requete =
                "reverse?lat=" + latitude
                + "&lon=" + longitude
                + "&format=xml"
                + "&addressdetails=1"
                + "&accept-language=fr";

        Document document = envoyerRequete(requete);

        if (document == null) {

            return "";
        }

        NodeList rues =
                document.getElementsByTagName("road");

        if (rues.getLength() > 0) {

            return rues.item(0).getTextContent().trim();
        }

        NodeList resultats =
                document.getElementsByTagName("result");

        if (resultats.getLength() > 0) {

            return resultats.item(0)
                    .getTextContent().trim();
        }

        return "";
    }

    // Recherche des adresses avec leurs coordonnees

    public static ArrayList<Adresse> rechercherPositions(
            String adresse) {

        ArrayList<Adresse> adresses = new ArrayList<>();

        if (adresse == null || adresse.isBlank()) {

            return adresses;
        }

        String recherche = URLEncoder.encode(
                adresse, StandardCharsets.UTF_8);

        String requete =
                "search?q=" + recherche
                + "&format=xml"
                + "&countrycodes=tn"
                + "&addressdetails=1"
                + "&limit=5"
                + "&accept-language=fr";

        Document document = envoyerRequete(requete);

        if (document == null) {

            return adresses;
        }

        NodeList places =
                document.getElementsByTagName("place");

        for (int i = 0; i < places.getLength(); i++) {

            Element place = (Element) places.item(i);

            String nom =
                    place.getAttribute("display_name");

            try {

                double latitude = Double.parseDouble(
                        place.getAttribute("lat"));

                double longitude = Double.parseDouble(
                        place.getAttribute("lon"));

                if (!nom.isBlank()
                        && Double.isFinite(latitude)
                        && Double.isFinite(longitude)
                        && Math.abs(latitude) <= 90
                        && Math.abs(longitude) <= 180) {

                    Adresse a = new Adresse(
                            nom, latitude, longitude);

                    adresses.add(a);
                }

            } catch (NumberFormatException e) {

                System.out.println("Coordonnees invalides");
            }
        }

        return adresses;
    }

    // Recherche des noms uniquement

    public static ArrayList<String> rechercherAdresses(
            String adresse) {

        ArrayList<String> noms = new ArrayList<>();

        for (Adresse a : rechercherPositions(adresse)) {

            if (!noms.contains(a.getNom())) {

                noms.add(a.getNom());
            }
        }

        return noms;
    }
}