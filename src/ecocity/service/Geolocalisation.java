package ecocity.service;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class Geolocalisation {

    public static class Position {

        public final double latitude;
        public final double longitude;
        public final double precision;
        public final String adresse;

        public Position(double latitude,
                double longitude, double precision) {

            this(latitude, longitude, precision, "");
        }

        public Position(double latitude,
                double longitude, double precision,
                String adresse) {

            this.latitude = latitude;
            this.longitude = longitude;
            this.precision = precision;
            this.adresse = adresse;
        }
    }

    // Recuperation de la position du citoyen

    public static CompletableFuture<Position> localiser(
            Consumer<String> ouvrir) {

        CompletableFuture<Position> resultat =
                new CompletableFuture<>();

        try {

            HttpServer serveur = HttpServer.create(
                    new InetSocketAddress("127.0.0.1", 0),
                    0);

            String chemin = "/" + UUID.randomUUID();

            serveur.createContext(chemin, e -> {

                if (!e.getRequestURI().getPath().equals(chemin)) {

                    repondre(e, 404, "Introuvable");
                    return;
                }

                if (e.getRequestMethod().equals("GET")) {

                    repondre(e, 200, page());
                    return;
                }

                if (!e.getRequestMethod().equals("POST")) {

                    repondre(e, 405, "Methode non autorisee");
                    return;
                }

                Position p;

                try {

                    String donnees = new String(
                            e.getRequestBody().readNBytes(256),
                            StandardCharsets.UTF_8);

                    p = lirePosition(donnees);

                } catch (Exception ex) {

                    try {

                        repondre(e, 400,
                                "Position indisponible");

                    } finally {

                        resultat.completeExceptionally(ex);
                    }

                    return;
                }

                try {

                    repondre(e, 200,
                            "Position recue. "
                            + "Revenez dans Win Nparki.");

                } finally {

                    resultat.complete(p);
                }
            });

            serveur.start();

            resultat.orTimeout(90, TimeUnit.SECONDS)
                    .whenComplete((p, ex) -> serveur.stop(0));

            ouvrir.accept(
                    "http://127.0.0.1:"
                    + serveur.getAddress().getPort()
                    + chemin);

        } catch (Exception ex) {

            resultat.completeExceptionally(ex);
        }

        // Recuperation du nom de la rue

        return resultat.thenApplyAsync(p -> {

            String adresse = "";

            if (p.precision <= 500) {

                adresse = Geocodage.rechercherRue(
                        p.latitude, p.longitude);
            }

            return new Position(
                    p.latitude,
                    p.longitude,
                    p.precision,
                    adresse);
        });
    }

    // Lecture et validation des coordonnees

    private static Position lirePosition(String donnees) {

        String[] valeurs = donnees.split(",");

        if (valeurs.length != 3) {

            throw new IllegalArgumentException(
                    "Position refusee ou indisponible");
        }

        double lat = Double.parseDouble(valeurs[0]);

        double lon = Double.parseDouble(valeurs[1]);

        double precision = Double.parseDouble(valeurs[2]);

        if (!Double.isFinite(lat)
                || !Double.isFinite(lon)
                || !Double.isFinite(precision)
                || Math.abs(lat) > 90
                || Math.abs(lon) > 180
                || precision < 0) {

            throw new IllegalArgumentException(
                    "Coordonnees invalides");
        }

        return new Position(lat, lon, precision);
    }

    // Envoi d'une reponse au navigateur

    private static void repondre(HttpExchange e,
            int statut, String texte) throws IOException {

        byte[] corps =
                texte.getBytes(StandardCharsets.UTF_8);

        e.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8");

        e.getResponseHeaders().set(
                "Cache-Control", "no-store");

        e.getResponseHeaders().set(
                "Referrer-Policy", "no-referrer");

        e.sendResponseHeaders(statut, corps.length);

        try (var flux = e.getResponseBody()) {

            flux.write(corps);
        }
    }

    // Page web de localisation

    private static String page() {

        return """
                <!doctype html>
                <html lang="fr">
                <head>

                    <meta charset="utf-8">
                    <title>Win Nparki ?</title>

                    <style>

                        body {
                            background: #141414;
                            color: white;
                            font-family: Arial, sans-serif;
                            text-align: center;
                            padding: 50px 20px;
                        }

                        h1 {
                            color: #BEF264;
                        }

                        p {
                            line-height: 1.5;
                        }

                        button {
                            background: #BEF264;
                            color: #141414;
                            border: none;
                            border-radius: 12px;
                            padding: 15px 25px;
                            font-size: 16px;
                            font-weight: bold;
                            cursor: pointer;
                        }

                        button:disabled {
                            opacity: 0.6;
                        }

                        a {
                            color: #BEF264;
                        }

                    </style>

                </head>

                <body>

                    <h1>WIN NPARKI ?</h1>

                    <p>Autorisez votre localisation.</p>

                    <p>
                        Vos coordonnees seront envoyees
                        a LocationIQ pour rechercher votre rue.
                        Vous pouvez aussi utiliser la saisie manuelle.
                    </p>

                    <button id="bouton" onclick="localiser()">
                        Autoriser ma position
                    </button>

                    <p id="message"></p>

                    <p>
                        <a href="https://locationiq.com/"
                           target="_blank" rel="noopener noreferrer">
                            Search by LocationIQ.com
                        </a>
                        <br>
                        <a href="https://www.openstreetmap.org/copyright"
                           target="_blank" rel="noopener noreferrer">
                            OpenStreetMap contributors
                        </a>
                    </p>

                    <script>

                    function envoyer(donnees) {

                        fetch(location.pathname, {

                            method: 'POST',
                            body: donnees

                        }).then(r => r.text()).then(t => {

                            document.getElementById('message')
                                .textContent = t;

                        }).catch(() => {

                            document.getElementById('message')
                                .textContent =
                                'Retournez dans Win Nparki.';
                        });
                    }

                    function localiser() {

                        document.getElementById('bouton')
                            .disabled = true;

                        document.getElementById('message')
                            .textContent =
                            'Localisation en cours...';

                        if (!navigator.geolocation) {

                            envoyer('erreur');
                            return;
                        }

                        navigator.geolocation.getCurrentPosition(

                            p => {

                                envoyer(
                                    p.coords.latitude + ',' +
                                    p.coords.longitude + ',' +
                                    p.coords.accuracy
                                );
                            },

                            e => envoyer('erreur'),

                            {
                                enableHighAccuracy: true,
                                timeout: 20000,
                                maximumAge: 0
                            }
                        );
                    }

                    </script>

                </body>
                </html>
                """;
    }
}