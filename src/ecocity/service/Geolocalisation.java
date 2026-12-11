package ecocity.service;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import java.io.IOException;
import java.io.ByteArrayInputStream;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

public class Geolocalisation {

    public static class Position {

        public final double latitude;
        public final double longitude;
        public final double precision;
        public final String adresse;

        public Position(double latitude,
                double longitude, double precision,
                String adresse) {

            this.latitude = latitude;
            this.longitude = longitude;
            this.precision = precision;
            this.adresse = adresse;
        }
    }

    public static CompletableFuture<Position> localiser(
            Consumer<String> ouvrir) {

        CompletableFuture<Position> resultat =
                new CompletableFuture<>();

        try {

            String cle =
                    System.getenv("GOOGLE_MAPS_API_KEY");

            if (cle == null || cle.isBlank()) {
                throw new IllegalStateException(
                        "Cle Google Maps non configuree");
            }

            HttpServer serveur = HttpServer.create(
                    new InetSocketAddress("127.0.0.1", 0),
                    0);

            String chemin = "/" + UUID.randomUUID();

            serveur.createContext(chemin, e -> {

                if (!e.getRequestMethod().equals("GET")
                        || !e.getRequestURI().getPath()
                                .equals(chemin)) {

                    repondre(e, 404, "Introuvable");
                    return;
                }

                String q = e.getRequestURI().getRawQuery();

                if (q == null) {

                    repondre(e, 200, """
                        <!doctype html>
                        <html lang="fr">
                        <meta charset="utf-8">

                        <h2>Win Nparki ?</h2>

                        <p>Autorisez votre localisation.
                        Les coordonnees seront utilisees
                        pour rechercher votre adresse
                        avec Google Geocoding.</p>

                        <button onclick="localiser()">
                            Autoriser ma position
                        </button>

                        <script>

                        function localiser() {

                            if (!navigator.geolocation) {
                                location.search = 'erreur';
                                return;
                            }

                            navigator.geolocation
                                .getCurrentPosition(p => {

                                    location.search =
                                        p.coords.latitude + ',' +
                                        p.coords.longitude + ',' +
                                        p.coords.accuracy;

                                }, e => {

                                    location.search = 'erreur';

                                }, {
                                    enableHighAccuracy: true,
                                    timeout: 20000,
                                    maximumAge: 0
                                });
                        }

                        </script>
                        </html>
                        """);

                    return;
                }

                try {

                    String[] valeurs = q.split(",");

                    if (valeurs.length != 3) {
                        throw new IllegalArgumentException();
                    }

                    double lat =
                            Double.parseDouble(valeurs[0]);

                    double lon =
                            Double.parseDouble(valeurs[1]);

                    double precision =
                            Double.parseDouble(valeurs[2]);

                    if (!Double.isFinite(lat)
                            || !Double.isFinite(lon)
                            || !Double.isFinite(precision)
                            || precision < 0
                            || Math.abs(lat) > 90
                            || Math.abs(lon) > 180) {

                        throw new IllegalArgumentException();
                    }

                    repondre(e, 200,
                            "Position recue. Revenez dans Win Nparki.");

                    resultat.complete(
                            new Position(lat, lon,
                                    precision, ""));

                } catch (Exception ex) {

                    resultat.completeExceptionally(
                            new IllegalStateException(
                                    "Position indisponible ou refusee"));

                    try {
                        repondre(e, 200,
                                "Localisation indisponible.");
                    } catch (IOException erreur) {
                        e.close();
                    }
                }
            });

            serveur.start();

            resultat.orTimeout(90, TimeUnit.SECONDS)
                    .whenComplete((p, ex) -> serveur.stop(0));

            try {

                ouvrir.accept(
                        "http://127.0.0.1:"
                        + serveur.getAddress().getPort()
                        + chemin);

            } catch (Exception ex) {

                resultat.completeExceptionally(ex);
            }

            return resultat.thenApplyAsync(p -> {

                try {

                    String adresse = adresseGoogle(
                            p.latitude, p.longitude, cle);

                    return new Position(
                            p.latitude,
                            p.longitude,
                            p.precision,
                            adresse);

                } catch (Exception ex) {

                    throw new IllegalStateException(
                            "Adresse indisponible. "
                            + "Utilisez la saisie manuelle.");
                }
            });

        } catch (Exception ex) {

            resultat.completeExceptionally(ex);

            return resultat;
        }
    }

    private static void repondre(HttpExchange e,
            int statut, String texte) throws IOException {

        byte[] corps =
                texte.getBytes(StandardCharsets.UTF_8);

        e.getResponseHeaders().set(
                "Content-Type",
                "text/html; charset=UTF-8");

        e.getResponseHeaders().set(
                "Cache-Control", "no-store");

        e.getResponseHeaders().set(
                "Referrer-Policy", "no-referrer");

        e.sendResponseHeaders(statut, corps.length);

        try (var flux = e.getResponseBody()) {
            flux.write(corps);
        }
    }

    private static String adresseGoogle(
            double lat, double lon, String cle)
            throws Exception {

        String url =
                "https://maps.googleapis.com/maps/api/geocode/xml?latlng="
                + lat + "," + lon
                + "&language=fr&key="
                + URLEncoder.encode(
                        cle, StandardCharsets.UTF_8);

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

            throw new IOException("Service indisponible");
        }

        DocumentBuilderFactory f =
                DocumentBuilderFactory.newInstance();

        f.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true);

        f.setExpandEntityReferences(false);

        Document doc = f.newDocumentBuilder().parse(
                new ByteArrayInputStream(reponse.body()));

        NodeList statuts =
                doc.getElementsByTagName("status");

        NodeList adresses =
                doc.getElementsByTagName("formatted_address");

        if (statuts.getLength() == 0
                || !statuts.item(0).getTextContent().equals("OK")
                || adresses.getLength() == 0) {

            throw new IOException("Adresse introuvable");
        }

        return adresses.item(0).getTextContent();
    }
}