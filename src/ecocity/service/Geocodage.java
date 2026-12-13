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

    public static ArrayList<String> rechercherAdresses(
            String adresse) {

        ArrayList<String> adresses = new ArrayList<>();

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

            if (!nom.isBlank()
                    && !adresses.contains(nom)) {

                adresses.add(nom);
            }
        }

        return adresses;
    }
}
