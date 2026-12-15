package ecocity.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.Label;
import javafx.stage.Window;
import javafx.util.Duration;
import ecocity.model.Place;
import ecocity.model.Ticket;

public class Chronometre extends Label {

    private Place place;
    private Ticket ticket;
    private boolean personnel;
    private Timeline chrono;
    private Window fenetre;

    private final ChangeListener<Boolean> visibilite =
            (obs, ancien, nouveau) -> actualiserLecture();

    private final ChangeListener<Window> changementFenetre =
            (obs, ancienne, nouvelle) -> lierFenetre(nouvelle);


    // constructeur du chronometre d'une place occupee
    public Chronometre(Place place, boolean personnel) {
        this.place = place;
        this.personnel = personnel;
        initialiser();
    }


    // constructeur du chronometre d'un ticket actif
    public Chronometre(Ticket ticket, boolean personnel) {
        this.ticket = ticket;
        this.personnel = personnel;
        initialiser();
    }


    // initialise le chronometre et actualise le temps chaque seconde
    private void initialiser() {

        getStyleClass().add("chrono-parking");
        setWrapText(true);

        chrono = new Timeline(new KeyFrame(
                Duration.seconds(1), e -> actualiser()));

        chrono.setCycleCount(Timeline.INDEFINITE);

        actualiser();

        sceneProperty().addListener((obs, ancienne, nouvelle) -> {

            if (ancienne != null) {
                ancienne.windowProperty()
                        .removeListener(changementFenetre);
            }

            lierFenetre(null);

            if (nouvelle != null) {
                nouvelle.windowProperty()
                        .addListener(changementFenetre);

                lierFenetre(nouvelle.getWindow());
            }
        });
    }


    // associe le chronometre a la fenetre actuelle
    private void lierFenetre(Window nouvelle) {

        if (fenetre != null) {
            fenetre.showingProperty()
                    .removeListener(visibilite);
        }

        fenetre = nouvelle;

        if (fenetre != null) {
            fenetre.showingProperty()
                    .addListener(visibilite);
        }

        actualiserLecture();
    }


    // arrete le chronometre lorsque la fenetre n'est plus affichee
    private void actualiserLecture() {

        if (fenetre != null && fenetre.isShowing()) {
            actualiser();
            chrono.play();
        } else {
            chrono.stop();
        }
    }


    // transforme les secondes en heures minutes et secondes
    public static String formater(long secondes) {

        if (secondes < 0) {
            return "Duree inconnue";
        }

        long heures = secondes / 3600;
        long minutes = (secondes % 3600) / 60;
        long reste = secondes % 60;

        return String.format("%02d:%02d:%02d",
                heures, minutes, reste);
    }


    // recupere le temps restant et affiche les alertes
    private void actualiser() {

        long secondes;

        if (ticket != null) {
            secondes = ticket.tempsRestant();
        } else {
            secondes = place.tempsRestant();
        }

        String texte = formater(secondes);

        getStyleClass().remove("chrono-alerte");

        if (secondes == 0) {

            getStyleClass().add("chrono-alerte");

            if (personnel) {
                texte += "\nWa9tek wfa !";
            } else {
                texte += "\nDepassee";
            }

        } else if (secondes > 0 && secondes <= 600) {

            getStyleClass().add("chrono-alerte");

            if (personnel) {
                texte += "\nWa9tek 9rib youfa !";
            }
        }

        setText(texte);
    }
}