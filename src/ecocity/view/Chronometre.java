
package ecocity.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.Label;
import javafx.stage.Window;
import javafx.util.Duration;
import java.util.function.LongSupplier;

public class Chronometre extends Label {
    private LongSupplier source;
    private boolean personnel;
    private Timeline chrono;
    private Window fenetre;

    private final ChangeListener<Boolean> visibilite =
            (obs, ancien, nouveau) -> actualiserLecture();

    private final ChangeListener<Window> changementFenetre =
            (obs, ancienne, nouvelle) -> lierFenetre(nouvelle);

    public Chronometre(LongSupplier source, boolean personnel) {
        this.source = source;
        this.personnel = personnel;

        getStyleClass().add("chrono-parking");
        setWrapText(true);

        chrono = new Timeline(new KeyFrame(Duration.seconds(1),
                e -> actualiser()));

        chrono.setCycleCount(Timeline.INDEFINITE);
        actualiser();

        sceneProperty().addListener((obs, ancienne, nouvelle) -> {
            if (ancienne != null) {
                ancienne.windowProperty().removeListener(changementFenetre);
            }

            lierFenetre(null);

            if (nouvelle != null) {
                nouvelle.windowProperty().addListener(changementFenetre);
                lierFenetre(nouvelle.getWindow());
            }
        });
    }

    private void lierFenetre(Window nouvelle) {
        if (fenetre != null) {
            fenetre.showingProperty().removeListener(visibilite);
        }

        fenetre = nouvelle;

        if (fenetre != null) {
            fenetre.showingProperty().addListener(visibilite);
        }

        actualiserLecture();
    }

    private void actualiserLecture() {
        if (fenetre != null && fenetre.isShowing()) {
            actualiser();
            chrono.play();
        } else {
            chrono.stop();
        }
    }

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

    private void actualiser() {
        long secondes = source.getAsLong();
        String texte = formater(secondes);

        getStyleClass().remove("chrono-alerte");

        if (secondes == 0) {
            getStyleClass().add("chrono-alerte");
            texte += personnel ? "\nWa9tek wfa !" : "\nDepassee";

        } else if (secondes > 0 && secondes <= 600) {
            getStyleClass().add("chrono-alerte");

            if (personnel) {
                texte += "\nWa9tek 9rib youfa !";
            }
        }

        setText(texte);
    }
}
