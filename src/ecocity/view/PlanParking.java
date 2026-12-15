
package ecocity.view;

import ecocity.model.Parking;
import ecocity.model.Place;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import java.util.function.Consumer;
import java.net.URL;

public class PlanParking extends VBox {
    public PlanParking(Parking parking, Consumer<Place> choix) {
        setSpacing(10);
        getStyleClass().add("parking-card");

        Label titre = new Label("Plan du parking");
        titre.getStyleClass().add("parking-sous-titre");
        getChildren().add(titre);

        int libres = parking.compterLibres();
        int reservees = 0;
        int occupees = 0;

        for (Place p : parking.getPlaces()) {
            if (p.getEtat() == Place.Etat.RESERVEE) {
                reservees++;
            } else if (p.getEtat() == Place.Etat.OCCUPEE) {
                occupees++;
            }
        }

        HBox stats = new HBox(8,
            statistique("Libres", libres, "stat-libre"),
            statistique("Reservees", reservees, "stat-reservee"),
            statistique("Occupees", occupees, "stat-occupee"));

        stats.setAlignment(Pos.CENTER);
        getChildren().add(stats);

        GridPane grille = new GridPane();
        grille.setHgap(6);
        grille.setVgap(6);

        for (int i = 0; i < 4; i++) {
            ColumnConstraints colonne = new ColumnConstraints();
            colonne.setPercentWidth(25);
            grille.getColumnConstraints().add(colonne);
        }

        int i = 0;

        for (Place p : parking.getPlaces()) {
            int colonne = i % 4;
            int ligne = (i / 4) * 2;

            if (colonne == 0 && ligne > 0) {
                Label voie = new Label("--- Circulation --->");
                voie.setMaxWidth(Double.MAX_VALUE);
                voie.setAlignment(Pos.CENTER);
                voie.getStyleClass().add("parking-info");
                grille.add(voie, 0, ligne - 1, 4, 1);
            }

            grille.add(dessinerPlace(p, choix), colonne, ligne);
            i++;
        }

        Label legende = new Label(
            "Vert : libre | Orange : reservee | Rouge : occupee");
        legende.setWrapText(true);
        legende.getStyleClass().add("parking-info");

        getChildren().addAll(grille, legende);
    }

    private VBox statistique(String nom, int n, String style) {
        Label valeur = new Label(String.valueOf(n));
        valeur.getStyleClass().add(style);

        Label texte = new Label(nom);
        texte.getStyleClass().add("parking-info");

        VBox bloc = new VBox(3, valeur, texte);
        bloc.setAlignment(Pos.CENTER);
        bloc.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bloc, Priority.ALWAYS);

        return bloc;
    }

    private Button dessinerPlace(Place p, Consumer<Place> choix) {
        VBox contenu = new VBox(5);
        contenu.setAlignment(Pos.CENTER);

        Label numero = new Label("P" + p.getNumero());
        contenu.getChildren().add(numero);

        Button bouton = new Button();
        bouton.setMaxWidth(Double.MAX_VALUE);
        bouton.setMinWidth(0);
        bouton.setMinHeight(115);
        bouton.setGraphic(contenu);
        bouton.getStyleClass().add("place-parking");

        if (p.getEtat() == Place.Etat.LIBRE) {
            bouton.getStyleClass().add("place-libre");

            Label symbole = new Label("P");
            symbole.getStyleClass().add("symbole-parking");

            contenu.getChildren().addAll(symbole, new Label("Libre"));

        } else if (p.getEtat() == Place.Etat.RESERVEE) {
            bouton.getStyleClass().add("place-reservee");
            contenu.getChildren().addAll(
                new Label("R"), new Label("Reservee"));

        } else {
            bouton.getStyleClass().add("place-occupee");

            URL image = getClass().getResource("images/car.png");

            if (image != null) {
                ImageView voiture =
                    new ImageView(new Image(image.toExternalForm()));

                voiture.setFitWidth(28);
                voiture.setFitHeight(28);
                voiture.setPreserveRatio(true);

                contenu.getChildren().add(voiture);
            } else {
                contenu.getChildren().add(new Label("Auto"));
            }

            Chronometre chrono =
                new Chronometre(p::tempsRestant, false);

            chrono.setMaxWidth(68);
            chrono.setMinWidth(0);

            contenu.getChildren().add(chrono);
        }

        bouton.setAccessibleText(
            "Place " + p.getNumero() + " " + p.getEtat());

        bouton.setOnAction(e -> choix.accept(p));

        return bouton;
    }
}
