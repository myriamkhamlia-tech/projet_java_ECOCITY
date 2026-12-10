package ecocity.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import ecocity.controller.ParkingController;
import ecocity.model.Utilisateur;

public class Main extends Application {

    private Stage stage;
    private ParkingController controller;
    private Utilisateur utilisateurConnecte;


    @Override
    public void start(Stage stage) {

        this.stage = stage;

        controller = new ParkingController();

        stage.setTitle("Win Nparki ?");

        accueil();

        stage.show();
    }


// interface d'accueil

    public void accueil() {

        Label titre = new Label("WIN NPARKI ?");
        titre.getStyleClass().add("titre");

        Label message = new Label("Parki tranquille, bla sabot.");

        Label choix = new Label("Enti chkoun ?");

        Button citoyen = bouton("Citoyen");
        Button municipal = bouton("Baladiya");
        Button gestionnaire = bouton("Gestionnaire");

        citoyen.setOnAction(e -> {
            connexion("Citoyen");
        });

        municipal.setOnAction(e -> {
            connexion("Baladiya");
        });

        gestionnaire.setOnAction(e -> {
            connexion("Gestionnaire");
        });

        Label bas = new Label("WinNparki - ECOCITY");

        VBox contenu = new VBox(25);

        contenu.setAlignment(Pos.CENTER);
        contenu.setPadding(new Insets(30));

        contenu.getChildren().addAll(
                titre, message, choix,
                citoyen, municipal, gestionnaire, bas
        );

        afficher(contenu);
    }


 // interface de connexion

    public void connexion(String role) {

        Label titre = new Label("Connexion");
        titre.getStyleClass().add("titre");

        Label message = new Label("Espace " + role);

        Label labelTel = new Label("Telephone");
        TextField telephone = new TextField();
        telephone.setPromptText("Numero de telephone");

        Label labelMdp = new Label("Mot de passe");
        PasswordField motDePasse = new PasswordField();
        motDePasse.setPromptText("Mot de passe");

        Button connecter = bouton("Connexion");
        Button retour = bouton("Retour");

        Label resultat = new Label("");

        connecter.setOnAction(e -> {

            String tel = telephone.getText();
            String mdp = motDePasse.getText();

            Utilisateur u = controller.connecter(
                    role, tel, mdp
            );

            if (u != null) {

                utilisateurConnecte = u;

                if (u.getRole().equals("Citoyen")) {
                    recherche();
                }

                else if (u.getRole().equals("Baladiya")) {
                    baladiya();
                }

                else if (u.getRole().equals("Gestionnaire")) {
                    gestion();
                }

            } else {

                resultat.setText("Identifiants incorrects");
            }
        });

        retour.setOnAction(e -> {
            accueil();
        });

        VBox contenu = new VBox(20);

        contenu.setAlignment(Pos.CENTER);
        contenu.setPadding(new Insets(40));

        contenu.getChildren().addAll(
                titre, message,
                labelTel, telephone,
                labelMdp, motDePasse,
                connecter, resultat
        );

        if (role.equals("Citoyen")) {

            Button inscrire = bouton("A3mel compte");

            inscrire.setOnAction(e -> {
                inscription();
            });

            contenu.getChildren().add(inscrire);
        }

        contenu.getChildren().add(retour);

        afficher(contenu);
    }


    // interface d'inscription

    public void inscription() {

        Label titre = new Label("A3mel compte");
        titre.getStyleClass().add("titre");

        Label labelNom = new Label("Nom");
        TextField nom = new TextField();

        Label labelTel = new Label("Telephone");
        TextField telephone = new TextField();

        Label labelMdp = new Label("Mot de passe");
        PasswordField motDePasse = new PasswordField();

        Label labelMat = new Label("Matricule");
        TextField matricule = new TextField();

        Button inscrire = bouton("Inscription");
        Button retour = bouton("Retour");

        Label resultat = new Label("");

        inscrire.setOnAction(e -> {

            try {

                controller.creerCompte(
                        nom.getText(),
                        telephone.getText(),
                        motDePasse.getText(),
                        matricule.getText()
                );

                resultat.setText("Compte cree avec succes");

            } catch (IllegalArgumentException ex) {

                resultat.setText(ex.getMessage());
            }
        });

        retour.setOnAction(e -> {
            connexion("Citoyen");
        });

        VBox contenu = new VBox(15);

        contenu.setAlignment(Pos.CENTER);
        contenu.setPadding(new Insets(40));

        contenu.getChildren().addAll(
                titre,
                labelNom, nom,
                labelTel, telephone,
                labelMdp, motDePasse,
                labelMat, matricule,
                inscrire, resultat, retour
        );

        afficher(contenu);
    }


    // espace citoyen

    public void recherche() {

        Label titre = new Label("Espace citoyen");
        titre.getStyleClass().add("titre");

        Label bienvenue = new Label(
                "Marhbe " + utilisateurConnecte.getNom()
        );

        Label message = new Label("Win theb taparki ?");

        Button quitter = bouton("Deconnexion");

        quitter.setOnAction(e -> {
            deconnexion();
        });

        VBox contenu = new VBox(20);

        contenu.setAlignment(Pos.CENTER);

        contenu.getChildren().addAll(
                titre, bienvenue, message, quitter
        );

        afficher(contenu);
    }


    // espace municipal

    public void baladiya() {

        Label titre = new Label("Espace Baladiya");
        titre.getStyleClass().add("titre");

        Label bienvenue = new Label(
                "Marhbe " + utilisateurConnecte.getNom()
        );

        Label message = new Label("Gestion des zones");

        Button quitter = bouton("Deconnexion");

        quitter.setOnAction(e -> {
            deconnexion();
        });

        VBox contenu = new VBox(20);

        contenu.setAlignment(Pos.CENTER);

        contenu.getChildren().addAll(
                titre, bienvenue, message, quitter
        );

        afficher(contenu);
    }


// espace gestionnaire

    public void gestion() {

        Label titre = new Label("Espace gestionnaire");
        titre.getStyleClass().add("titre");

        Label bienvenue = new Label(
                "Marhbe " + utilisateurConnecte.getNom()
        );

        Label message = new Label("Gestion du parking");

        Button quitter = bouton("Deconnexion");

        quitter.setOnAction(e -> {
            deconnexion();
        });

        VBox contenu = new VBox(20);

        contenu.setAlignment(Pos.CENTER);

        contenu.getChildren().addAll(
                titre, bienvenue, message, quitter
        );

        afficher(contenu);
    }


// deconnexion

    public void deconnexion() {

        utilisateurConnecte = null;

        accueil();
    }


    // creation des boutons

    private Button bouton(String texte) {

        Button b = new Button(texte);

        b.setPrefWidth(340);
        b.setPrefHeight(50);

        return b;
    }


// affichage d'une scene

    public void afficher(VBox contenu) {

        Scene scene = new Scene(contenu, 430, 760);

        scene.getStylesheets().add(
                Main.class.getResource("style.css").toExternalForm()
        );

        stage.setScene(scene);
    }


    public static void main(String[] args) {

        launch(args);
    }
}