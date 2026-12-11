package ecocity.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.io.ByteArrayInputStream;

import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

public class Geocodage {

    public static String rechercherRue(
            double latitude, double longitude) {

        String cle = System.getenv("LOCATIONIQ_API_KEY");

        if (cle == null || cle.isBlank()) {
            return "";
        }

        try {

            String url =
                "https://eu1.locationiq.com/v1/reverse"
                + "?key=" + URLEncoder.encode(
                        cle, StandardCharsets.UTF_8)
                + "&lat=" + latitude
                + "&lon=" + longitude
                + "&format=xml"
                + "&addressdetails=1"
                + "&accept-language=fr";

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            HttpRequest requete =
                    HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<byte[]> reponse =
                    client.send(requete,
                            HttpResponse.BodyHandlers.ofByteArray());

            if (reponse.statusCode() != 200) {
                return "";
            }

            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true);

            factory.setExpandEntityReferences(false);

            Document document =
                    factory.newDocumentBuilder().parse(
                        new ByteArrayInputStream(reponse.body()));

            NodeList rues =
                    document.getElementsByTagName("road");

            if (rues.getLength() > 0) {

                return rues.item(0).getTextContent();
            }

            return "";

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            return "";

        } catch (Exception e) {

            return "";
        }
    }
}
