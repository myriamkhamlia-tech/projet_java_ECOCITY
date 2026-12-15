
package ecocity.test;

import ecocity.controller.ParkingController;
import ecocity.model.*;
import ecocity.view.*;
import java.time.LocalDateTime;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TestInterfacesParking extends Application
        implements NavigationParking {

    private Stage stage;
    private ParkingController controller;
    private Citoyen citoyen;
    private EspaceParking espaceParking;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        controller = new ParkingController();
        citoyen = controller.creerCompte("Ali", "22123456",
                "1234", "123 TUN 4567");
        espaceParking = new EspaceParking(controller, citoyen, this);

        if (!Chronometre.formater(3661).equals("01:01:01")
                || !Chronometre.formater(0).equals("00:00:00")
                || !Chronometre.formater(-1).equals("Duree inconnue")) {
            throw new IllegalStateException("Erreur de format du chrono");
        }

        System.out.println("Format du chronometre : OK");
        stage.setTitle("Win Nparki - Test parking");
        deconnexion();
        stage.show();
    }

    @Override
    public void afficher(VBox contenu) {
        Scene scene = new Scene(contenu, 430, 760);
        scene.getStylesheets().add(getClass()
                .getResource("/ecocity/view/style.css").toExternalForm());
        stage.setScene(scene);
    }

    @Override
    public void deconnexion() {
        VBox menu = new VBox(15);
        menu.setPadding(new Insets(25));
        Button citoyen = new Button("Tester citoyen Ali");
        citoyen.setOnAction(e -> retourCitoyen());
        Button gestionnaire = new Button("Tester gestionnaire Centre-ville");
        gestionnaire.setOnAction(e -> ouvrirGestionnaire());
        menu.getChildren().addAll(new Label("Test des interfaces (en memoire)"),
                citoyen, gestionnaire);
        afficher(menu);
    }

    @Override
    public void retourCitoyen() {
        VBox menu = new VBox(12);
        menu.setPadding(new Insets(20));
        menu.getChildren().add(new Label("Marhbe Ali"));
        VBox actif = espaceParking.stationnementActif();
        if (actif != null) {
            menu.getChildren().add(actif);
        }
        Button parkings = new Button("Parkinget a9reb lik");
        parkings.setOnAction(e -> espaceParking.afficher(36.802, 10.182,
                LocalDateTime.now().withSecond(0).withNano(0), 60));
        Button tickets = new Button("Mes tickets");
        tickets.setOnAction(e -> ouvrirTickets());
        Button retour = new Button("Changer de profil");
        retour.setOnAction(e -> deconnexion());
        menu.getChildren().addAll(parkings, tickets, retour);
        afficher(menu);
    }

    @Override
    public void ouvrirTickets() {
        espaceParking.afficherTickets();
    }

    @Override
    public void ouvrirGestionnaire() {
        Utilisateur g = controller.connecter("Gestionnaire", "99123456", "abcd");
        new EspaceGestionnaire(controller, g, this).afficher();
    }

    @Override
    public boolean enregistrerDonnees() {
        return true;
    }

    @Override
    public void ouvrirLien(String url) {
        getHostServices().showDocument(url);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
