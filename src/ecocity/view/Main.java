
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import ecocity.controller.ParkingController;
import ecocity.model.Utilisateur;
import java.io.File;
import java.io.IOException;

import javafx.scene.control.Alert;
import javafx.application.Platform;

import ecocity.service.Sauvegarde;

public class Main extends Application {

    private Stage stage;
    private ParkingController controller;
    private Utilisateur utilisateurConnecte;
    private File fichier = new File("winnparki.dat");


    @Override
    public void start(Stage stage) {

        this.stage = stage;

        try {

            if (fichier.exists()) {

                controller = Sauvegarde.charger(fichier);

            } else {

                controller = new ParkingController();
            }

        } catch (IOException | ClassNotFoundException e) {

            Alert alerte = new Alert(Alert.AlertType.ERROR);

            alerte.setContentText(
                    "Impossible de charger les donnees."
            );

            alerte.showAndWait();

            Platform.exit();

            return;
        }

        stage.setTitle("Win Nparki ?");

        accueil();
        stage.setOnCloseRequest(e -> {

            if (!enregistrerDonnees()) {

                e.consume();  }  });

        stage.show();
    }


    // interface d'accueil

    public void accueil() {

        ImageView logo = icone("location.png", 75);

        Label titre = new Label("WIN NPARKI ?");
        titre.getStyleClass().add("titre");

        Label message = new Label(
                "Parki tranquille, bla sabot."
        );

        Label choix = new Label("Enti chkoun ?");
        choix.getStyleClass().add("sous-titre");

        Button citoyen = boutonProfil(
                "Citoyen",
                "Lawwej win taparki",
                "car.png"
        );

        Button municipal = boutonProfil(
                "Baladiya",
                "Gestion des zones",
                "municipalite.png"
        );

        Button gestionnaire = boutonProfil(
                "Gestionnaire",
                "Gestion du parking",
                "parking.png"
        );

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
        bas.getStyleClass().add("footer");

        VBox contenu = new VBox(20);

        contenu.setAlignment(Pos.CENTER);
        contenu.setPadding(new Insets(30));

        contenu.getChildren().addAll(
                logo,
                titre,
                message,
                choix,
                citoyen,
                municipal,
                gestionnaire,
                bas
        );

        afficher(contenu);
    }


    // interface de connexion

    public void connexion(String role) {

        ImageView logo = icone("location.png", 60);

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

        retour.getStyleClass().add("secondaire");

        Label resultat = new Label("");
        resultat.getStyleClass().add("erreur");
        resultat.setWrapText(true);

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

                } else if (u.getRole().equals("Baladiya")) {

                    baladiya();

                } else if (u.getRole().equals("Gestionnaire")) {

                    gestion();
                }

            } else {

                resultat.setText("Identifiants incorrects");
            }
        });

        retour.setOnAction(e -> {
            accueil();
        });

        VBox contenu = new VBox(15);

        contenu.setAlignment(Pos.CENTER);
        contenu.setPadding(new Insets(40));

        contenu.getChildren().addAll(
                logo,
                titre,
                message,
                labelTel,
                telephone,
                labelMdp,
                motDePasse,
                connecter,
                resultat
        );

        if (role.equals("Citoyen")) {

            Button inscrire = bouton("A3mel compte");

            inscrire.getStyleClass().add("secondaire");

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

        ImageView logo = icone("location.png", 50);

        Label titre = new Label("A3mel compte");
        titre.getStyleClass().add("titre");

        Label labelNom = new Label("Nom");

        TextField nom = new TextField();
        nom.setPromptText("Essem w la9ab");

        Label labelTel = new Label("Telephone");

        TextField telephone = new TextField();
        telephone.setPromptText("Numero de telephone");

        Label labelMdp = new Label("Mot de passe");

        PasswordField motDePasse = new PasswordField();
        motDePasse.setPromptText("Mot de passe");

        Label labelMat = new Label("Matricule");

        TextField matricule = new TextField();
        matricule.setPromptText("123 TUN 4567");

        Button inscrire = bouton("Inscription");

        Button retour = bouton("Retour");
        retour.getStyleClass().add("secondaire");

        Label resultat = new Label("");
        resultat.setWrapText(true);

        inscrire.setOnAction(e -> {

            try {

                controller.creerCompte(
                        nom.getText(),
                        telephone.getText(),
                        motDePasse.getText(),
                        matricule.getText()
                );

                if (enregistrerDonnees()) {

                    resultat.setText("Compte cree avec succes");

                } else {

                    resultat.setText("Compte cree mais non sauvegarde");
                }
                resultat.getStyleClass().remove("erreur");

                resultat.getStyleClass().add("succes");

                inscrire.setDisable(true);

            } catch (IllegalArgumentException ex) {

                resultat.setText(ex.getMessage());

                resultat.getStyleClass().remove("succes");

                resultat.getStyleClass().add("erreur");
            }
        });

        retour.setOnAction(e -> {
            connexion("Citoyen");
        });

        VBox contenu = new VBox(10);

        contenu.setAlignment(Pos.CENTER);
        contenu.setPadding(new Insets(35));

        contenu.getChildren().addAll(
                logo,
                titre,
                labelNom,
                nom,
                labelTel,
                telephone,
                labelMdp,
                motDePasse,
                labelMat,
                matricule,
                inscrire,
                resultat,
                retour
        );

        afficher(contenu);
    }


    // espace citoyen

    public void recherche() {

        ImageView logo = icone("location.png", 75);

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
        contenu.setPadding(new Insets(30));

        contenu.getChildren().addAll(
                logo,
                titre,
                bienvenue,
                message,
                quitter
        );

        afficher(contenu);
    }


    // espace municipal

    public void baladiya() {

        ImageView logo = icone("location.png", 75);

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
        contenu.setPadding(new Insets(30));

        contenu.getChildren().addAll(
                logo,
                titre,
                bienvenue,
                message,
                quitter
        );

        afficher(contenu);
    }


    // espace gestionnaire

    public void gestion() {

        ImageView logo = icone("location.png", 75);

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
        contenu.setPadding(new Insets(30));

        contenu.getChildren().addAll(
                logo,
                titre,
                bienvenue,
                message,
                quitter
        );

        afficher(contenu);
    }


    // deconnexion de l'utilisateur

    public void deconnexion() {

        utilisateurConnecte = null;

        accueil();
    }


    // creation d'un bouton simple

    private Button bouton(String texte) {

        Button b = new Button(texte);

        b.setPrefWidth(340);
        b.setPrefHeight(50);

        return b;
    }


    // chargement d'une image

    private ImageView icone(String nom, int taille) {

        Image image = new Image(
                Main.class.getResourceAsStream(
                        "images/" + nom
                )
        );

        ImageView vue = new ImageView(image);

        vue.setFitWidth(taille);
        vue.setFitHeight(taille);
        vue.setPreserveRatio(true);

        return vue;
    }


    // creation d'un bouton avec image et description

    private Button boutonProfil(String nom,
            String description, String image) {

        ImageView symbole = icone(image, 35);

        Label titre = new Label(nom);

        titre.getStyleClass().add("profil-titre");

        Label texte = new Label(description);

        texte.getStyleClass().add("profil-description");

        VBox informations = new VBox(4);

        informations.setAlignment(Pos.CENTER_LEFT);

        informations.getChildren().add(titre);
        informations.getChildren().add(texte);

        Label fleche = new Label("›");

        fleche.getStyleClass().add("profil-fleche");

        HBox ligne = new HBox(15);

        ligne.setAlignment(Pos.CENTER_LEFT);

        ligne.setPrefWidth(300);

        HBox.setHgrow(informations, Priority.ALWAYS);

        ligne.getChildren().add(symbole);
        ligne.getChildren().add(informations);
        ligne.getChildren().add(fleche);

        Button b = new Button();

        b.setGraphic(ligne);
        b.setPrefSize(340, 80);
        b.setAccessibleText(nom);

        return b;
    }


    // affichage d'une scene avec le style CSS

    public void afficher(VBox contenu) {

        Scene scene = new Scene(contenu, 430, 760);

        scene.getStylesheets().add(
                Main.class.getResource("style.css")
                        .toExternalForm()
        );

        stage.setScene(scene);
    }
    
    
    public boolean enregistrerDonnees() {

        try {

            Sauvegarde.enregistrer(controller, fichier);

            return true;

        } catch (IOException e) {

            Alert alerte = new Alert(Alert.AlertType.ERROR);

            alerte.setContentText(
                    "Erreur lors de la sauvegarde."
            );

            alerte.showAndWait();

            return false;
        }
    }


    public static void main(String[] args) {

        launch(args);
    }

}
