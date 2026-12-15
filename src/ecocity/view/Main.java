package ecocity.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.application.Platform;

import ecocity.controller.ParkingController;
import ecocity.model.Utilisateur;
import ecocity.service.Sauvegarde;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import javafx.scene.control.Separator;

// gère la fenêtre principale de Win Nparki et la navigation entre ses écrans.
public class Main extends Application implements NavigationZones {

    private Stage stage;
    private ParkingController controller;

    // ce champ vaut null quand aucun utilisateur n'est connecté.
    private Utilisateur utilisateurConnecte;
    private File fichier = new File("winnparki.dat");

    // initialise les données et affiche le premier écran au lancement de JavaFX.
    @Override
    public void start(Stage stage) {
        this.stage = stage;

        // charge les données enregistrées ou crée un contrôleur si le fichier est absent.
        try {
            if (fichier.exists()) {
                controller = Sauvegarde.charger(fichier);
            } else {
                controller = new ParkingController();
            }
        } catch (IOException | ClassNotFoundException e) {
            // affiche l'erreur de chargement avant de quitter l'application.
            Alert alerte = new Alert(Alert.AlertType.ERROR);
            alerte.setContentText("Impossible de charger les donnees.");
            alerte.showAndWait();
            Platform.exit();
            return;
        }

        stage.setTitle("Win Nparki ?");
        bienvenue();

        // garde la fenêtre ouverte si la sauvegarde échoue pour permettre un nouvel essai.
        stage.setOnCloseRequest(e -> {
            if (!enregistrerDonnees()) {
                e.consume();
            }
        });

        stage.show();
    }

    // affiche la page de bienvenue et donne accès au choix du profil.
    public void bienvenue() {
        ImageView logo = icone("location.png", 78);

        Label titre = new Label("Win Nparki");    
        titre.getStyleClass().add("intro-titre");

        Label message = new Label(
                "Parking intelligent\npour une ville plus fluide");
        message.getStyleClass().add("intro-message");
        message.setWrapText(true);

        // utilise l'espace libre de la page pour placer le bouton plus bas.
        VBox espace = new VBox();
        VBox.setVgrow(espace, Priority.ALWAYS);

        Button commencer = bouton("Commencer →");
        commencer.setMaxWidth(310);
        commencer.getStyleClass().add("intro-bouton");
        commencer.setOnAction(e -> accueil());

        VBox contenu = new VBox(14);
        contenu.setAlignment(Pos.TOP_CENTER);
        contenu.setPadding(new Insets(120, 30, 45, 30));        contenu.getStyleClass().add("intro-page");
        contenu.getChildren().addAll(logo, titre, message, espace, commencer);

        afficher(contenu);
    }

    // présente les trois profils et ouvre le formulaire de connexion du profil choisi.
    public void accueil() {
        Button retour = new Button("← Retour");
        retour.getStyleClass().add("secondaire");
        retour.setOnAction(e -> bienvenue());

        HBox navigation = new HBox(retour);
        navigation.setAlignment(Pos.CENTER_LEFT);
        navigation.setMaxWidth(340);

        ImageView logo = icone("location.png", 54);

        Label choix = new Label("Enti chkoun ?");
        choix.getStyleClass().add("titre");

        Label message = new Label("Choisis ton espace");
        message.getStyleClass().add("footer");

        Button citoyen = boutonProfil("Citoyen", "Lawwej win taparki", "car.png");
        citoyen.getStyleClass().add("profil-citoyen");

        Button municipal = boutonProfil("Baladiya", "Gestion des zones", "municipalite.png");
        Button gestionnaire = boutonProfil("Gestionnaire", "Gestion du parking", "parking.png");

        // transmet le rôle sélectionné à la méthode qui construit le formulaire.
        citoyen.setOnAction(e -> connexion("Citoyen"));
        municipal.setOnAction(e -> connexion("Baladiya"));
        gestionnaire.setOnAction(e -> connexion("Gestionnaire"));

        // occupe l'espace libre pour pousser l'illustration et le pied de page vers le bas.
        VBox espace = new VBox();
        VBox.setVgrow(espace, Priority.ALWAYS);

        ImageView illustration = icone("design-profils.png", 340);

        Label bas = new Label("WinNparki - ECOCITY");
        bas.getStyleClass().add("footer");

        VBox contenu = new VBox(16);
        contenu.setAlignment(Pos.TOP_CENTER);
        contenu.setPadding(new Insets(30));
        contenu.getStyleClass().add("accueil-page");
        contenu.getChildren().addAll(
                navigation,
                logo,
                choix,
                message,
                citoyen,
                municipal,
                gestionnaire,
                espace,
                illustration,
                bas
        );

        afficher(contenu);
    }

 // organise la page de connexion selon le profil

    public void connexion(String role) {

        Button fleche = new Button("←");
        fleche.getStyleClass().add("auth-retour");
        fleche.setOnAction(e -> accueil());

        HBox navigation = new HBox(fleche);
        navigation.setAlignment(Pos.CENTER_LEFT);
        navigation.setMaxWidth(340);

        TextField telephone = new TextField();
        PasswordField motDePasse = new PasswordField();

        Label resultat = new Label("");
        resultat.getStyleClass().add("erreur");
        resultat.setWrapText(true);
        resultat.setVisible(false);
        resultat.setManaged(false);

        Button connecter = bouton("Se connecter");
        connecter.getStyleClass().add("auth-action");
        connecter.setMaxWidth(Double.MAX_VALUE);

        connecter.setOnAction(e -> verifierConnexion(
                role, telephone, motDePasse, resultat));

        VBox formulaire = new VBox(14,
                champTelephone(telephone),
                champMotDePasse(motDePasse),
                connecter,
                resultat);

        formulaire.setMaxWidth(340);
        formulaire.setAlignment(Pos.CENTER);

        if (role.equals("Citoyen")) {
            formulaire.getChildren().add(
                    creationCompte());
        }

        Button retour = bouton("← Retour");
        retour.getStyleClass().add("auth-secondaire");
        retour.setMaxWidth(Double.MAX_VALUE);
        retour.setOnAction(e -> accueil());

        formulaire.getChildren().add(retour);

        VBox contenu = new VBox(28);
        contenu.setAlignment(Pos.TOP_CENTER);
        contenu.setPadding(new Insets(25, 30, 25, 30));

        contenu.getStyleClass().addAll(
                "auth-page", "auth-compact");

        contenu.getChildren().addAll(
                navigation,
                enteteConnexion(role),
                formulaire);

        afficher(contenu);
    }
    
    
 // affiche le titre et l'icone du profil selectionne

    private VBox enteteConnexion(String role) {

        ImageView logo = icone("auth-utilisateur.png", 38);

        if (role.equals("Baladiya")) {

            logo = icone("municipalite.png", 38);

        } else if (role.equals("Gestionnaire")) {

            logo = icone("parking.png", 38);
        }

        VBox cercle = new VBox(logo);

        cercle.setAlignment(Pos.CENTER);
        cercle.setPrefSize(70, 70);
        cercle.setMaxSize(70, 70);

        cercle.getStyleClass().add("auth-icone");

        Label titre = new Label("Espace " + role);
        titre.getStyleClass().add("auth-titre");

        VBox entete = new VBox(12, cercle, titre);
        entete.setAlignment(Pos.CENTER);

        return entete;
    }
    
    
    
 // construit le champ de saisie du numero de telephone

    private HBox champTelephone(TextField telephone) {

        Label labelTel = new Label("Numero de telephone");
        labelTel.getStyleClass().add("auth-label");

        Label indicatif = new Label("+216");

        telephone.setPromptText("99 123 456");

        HBox ligneTel = new HBox(5, indicatif, telephone);
        ligneTel.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(telephone, Priority.ALWAYS);

        VBox informations = new VBox(2, labelTel, ligneTel);

        HBox champ = new HBox(10,
                icone("auth-telephone.png", 20),
                informations);

        champ.setAlignment(Pos.CENTER_LEFT);
        champ.getStyleClass().add("auth-champ");

        HBox.setHgrow(informations, Priority.ALWAYS);

        return champ;
    }
    
    
 // construit le champ de saisie du mot de passe

    private HBox champMotDePasse(PasswordField motDePasse) {

        motDePasse.setPromptText("Mot de passe");

        HBox champ = new HBox(10,
                icone("auth-motdepasse.png", 20),
                motDePasse);

        champ.setAlignment(Pos.CENTER_LEFT);
        champ.getStyleClass().add("auth-champ");

        HBox.setHgrow(motDePasse, Priority.ALWAYS);

        return champ;
    }
    
    
 // affiche le bouton de creation de compte du citoyen

    private VBox creationCompte() {

        Separator gauche = new Separator();
        Separator droite = new Separator();

        Label ou = new Label("ou");

        HBox separation = new HBox(12, gauche, ou, droite);
        separation.setAlignment(Pos.CENTER);

        HBox.setHgrow(gauche, Priority.ALWAYS);
        HBox.setHgrow(droite, Priority.ALWAYS);

        Button inscrire = bouton("Creer un compte");

        inscrire.setGraphic(
                icone("auth-utilisateur.png", 19));

        inscrire.getStyleClass().add("auth-secondaire");
        inscrire.setMaxWidth(Double.MAX_VALUE);

        inscrire.setOnAction(e -> inscription());

        VBox bloc = new VBox(14, separation, inscrire);
        bloc.setAlignment(Pos.CENTER);

        return bloc;
    }
    
 // verifie les identifiants et ouvre l'espace correspondant

    private void verifierConnexion(String role,
            TextField telephone,
            PasswordField motDePasse,
            Label resultat) {

        String tel = telephone.getText();
        String mdp = motDePasse.getText();

        Utilisateur u = controller.connecter(role, tel, mdp);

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

            resultat.setVisible(true);
            resultat.setManaged(true);
        }
    }
    
    // affiche le formulaire de création d'un compte citoyen.

   // organise le formulaire de creation de compte

   public void inscription() {

     Button fleche = new Button("←");
     fleche.getStyleClass().add("auth-retour");
     fleche.setOnAction(e -> connexion("Citoyen"));

     HBox navigation = new HBox(fleche);
     navigation.setAlignment(Pos.CENTER_LEFT);
     navigation.setMaxWidth(340);

     TextField nom = new TextField();
     TextField telephone = new TextField();
     PasswordField motDePasse = new PasswordField();
     TextField matricule = new TextField();

     Label resultat = new Label("");
     resultat.setWrapText(true);
     resultat.setVisible(false);
     resultat.setManaged(false);

     Button inscrire = bouton("Creer mon compte");
     inscrire.getStyleClass().add("auth-action");
     inscrire.setMaxWidth(Double.MAX_VALUE);

     inscrire.setOnAction(e -> verifierInscription(
             nom, telephone, motDePasse,
             matricule, resultat, inscrire));

     Button retour = bouton("← Retour");
     retour.getStyleClass().add("auth-secondaire");
     retour.setMaxWidth(Double.MAX_VALUE);

     retour.setOnAction(e -> connexion("Citoyen"));

     VBox formulaire = new VBox(12,
             champTexte(nom, "Essem w la9ab",
                     "auth-utilisateur.png"),
             champTelephone(telephone),
             champMotDePasse(motDePasse),
             champTexte(matricule, "123 TUN 4567",
                     "car.png"),
             inscrire,
             resultat,
             retour);

     formulaire.setMaxWidth(340);

     VBox contenu = new VBox(22);
     contenu.setAlignment(Pos.TOP_CENTER);
     contenu.setPadding(new Insets(25, 30, 25, 30));

     contenu.getStyleClass().addAll(
             "auth-page", "auth-compact");

     contenu.getChildren().addAll(
             navigation,
             enteteInscription(),
             formulaire);

     afficher(contenu);
 }
  

// affiche le titre et l'icone de la page d'inscription

private VBox enteteInscription() {

    ImageView logo = icone("auth-utilisateur.png", 38);

    VBox cercle = new VBox(logo);
    cercle.setAlignment(Pos.CENTER);
    cercle.setPrefSize(70, 70);
    cercle.setMaxSize(70, 70);
    cercle.getStyleClass().add("auth-icone");

    Label titre = new Label("Creer un compte");
    titre.getStyleClass().add("auth-titre");

    Label message = new Label("Bienvenue sur WinNparki");
    message.getStyleClass().add("footer");

    VBox entete = new VBox(10,
            cercle, titre, message);

    entete.setAlignment(Pos.CENTER);

    return entete;
}
  


//construit un champ de saisie avec une icone

private HBox champTexte(TextField champ,
     String indication, String image) {

 champ.setPromptText(indication);

 HBox ligne = new HBox(10,
         icone(image, 20), champ);

 ligne.setAlignment(Pos.CENTER_LEFT);
 ligne.getStyleClass().add("auth-champ");

 HBox.setHgrow(champ, Priority.ALWAYS);

 return ligne;
}
   

   

//verifie les informations et enregistre le nouveau compte

private void verifierInscription(
     TextField nom,
     TextField telephone,
     PasswordField motDePasse,
     TextField matricule,
     Label resultat,
     Button inscrire) {

 resultat.setVisible(true);
 resultat.setManaged(true);

 try {

     controller.creerCompte(
             nom.getText(),
             telephone.getText(),
             motDePasse.getText(),
             matricule.getText());

     resultat.getStyleClass().removeAll(
             "erreur", "succes");

     if (enregistrerDonnees()) {

         resultat.setText("Compte cree avec succes");
         resultat.getStyleClass().add("succes");

     } else {

         resultat.setText("Compte cree mais non sauvegarde");
         resultat.getStyleClass().add("erreur");
     }

     inscrire.setDisable(true);

 } catch (IllegalArgumentException ex) {

     resultat.setText(ex.getMessage());

     resultat.getStyleClass().remove("succes");
     resultat.getStyleClass().add("erreur");
 }
}


    // ouvre la recherche de stationnement pour un citoyen connecté.
    public void recherche() {
        // renvoie au choix du profil si la session est absente ou si le rôle diffère.
        if (utilisateurConnecte == null
                || !"Citoyen".equals(utilisateurConnecte.getRole())) {
            deconnexion();
            return;
        }

        // la vue reçoit le contrôleur, le compte connecté et l'accès à la navigation.
        EspaceCitoyen espace = new EspaceCitoyen(controller, utilisateurConnecte, this);
        espace.afficher();
    }

    // ouvre l'espace municipal après avoir vérifié que le compte a le rôle Baladiya.
    public void baladiya() {
        if (utilisateurConnecte == null
                || !"Baladiya".equals(utilisateurConnecte.getRole())) {
            deconnexion();
            return;
        }

        EspaceMunicipal espace = new EspaceMunicipal(controller, utilisateurConnecte, this);
        espace.afficher();
    }

    // affiche l'accueil du gestionnaire après avoir vérifié son rôle.
    public void gestion() {
        if (utilisateurConnecte == null
                || !"Gestionnaire".equals(utilisateurConnecte.getRole())) {
            deconnexion();
            return;
        }

        ImageView logo = icone("location.png", 75);
        Label titre = new Label("Espace gestionnaire");
        titre.getStyleClass().add("titre");
        Label bienvenue = new Label("Marhbe " + utilisateurConnecte.getNom());
        Label message = new Label("Gestion du parking");

        // informe le gestionnaire que les outils de gestion sont en cours d'intégration.
        Label information = new Label("Fonctionnalite en cours d'integration.");
        information.setWrapText(true);

        Button quitter = bouton("Deconnexion");
        quitter.setOnAction(e -> {
            deconnexion();
        });

        VBox contenu = new VBox(20);
        contenu.setAlignment(Pos.CENTER);
        contenu.setPadding(new Insets(30));
        contenu.getChildren().addAll(logo, titre, bienvenue, message, information, quitter);

        afficher(contenu);
    }

    // reçoit la position et le créneau demandés pour rechercher les parkings proches.
    @Override
    public void ouvrirParkings(
            double latitude,
            double longitude,
            LocalDateTime arrivee,
            int minutes) {
        if (utilisateurConnecte == null
                || !"Citoyen".equals(utilisateurConnecte.getRole())) {
            return;
        }

        // affiche une boîte d'information pendant l'intégration de la recherche.
        Alert alerte = new Alert(Alert.AlertType.INFORMATION);
        alerte.setTitle("Win Nparki ?");
        alerte.setHeaderText("Parkinget a9reb lik");
        alerte.setContentText("Fonctionnalite en cours d'integration.");
        alerte.showAndWait();
    }

    // affiche le message de la rubrique « Mes tickets » pour un citoyen connecté.
    @Override
    public void ouvrirTickets() {
        if (utilisateurConnecte == null
                || !"Citoyen".equals(utilisateurConnecte.getRole())) {
            return;
        }

        Alert alerte = new Alert(Alert.AlertType.INFORMATION);
        alerte.setTitle("Win Nparki ?");
        alerte.setHeaderText("Mes tickets");
        alerte.setContentText("Fonctionnalite en cours d'integration.");
        alerte.showAndWait();
    }

    // renvoie null en attendant l'intégration du panneau de stationnement actif.
    @Override
    public VBox stationnementActif() {
        return null;
    }

    // ouvre le lien dans le navigateur par défaut via les services JavaFX.
    @Override
    public void ouvrirLien(String url) {
        getHostServices().showDocument(url);
    }

    // efface le compte de la session puis revient au choix du profil.
    @Override
    public void deconnexion() {
        utilisateurConnecte = null;
        accueil();
    }

    // applique les mêmes dimensions préférées aux boutons simples.
    private Button bouton(String texte) {
        Button b = new Button(texte);
        b.setPrefWidth(340);
        b.setPrefHeight(50);
        return b;
    }

    // charge une image depuis le dossier images du package ecocity.view.
    private ImageView icone(String nom, int taille) {
        Image image = new Image(Main.class.getResourceAsStream("images/" + nom));
        ImageView vue = new ImageView(image);

        // ajuste l'affichage à la taille demandée en conservant les proportions.
        vue.setFitWidth(taille);
        vue.setFitHeight(taille);
        vue.setPreserveRatio(true);
        return vue;
    }

    // construit un bouton de profil avec une icône, un titre et une description.
    private Button boutonProfil(String nom, String description, String image) {
        ImageView symbole = icone(image, 29);

        // centre l'icône dans un bloc de même taille pour tous les profils.
        VBox blocIcone = new VBox(symbole);
        blocIcone.setAlignment(Pos.CENTER);
        blocIcone.setMinSize(48, 48);
        blocIcone.setPrefSize(48, 48);
        blocIcone.getStyleClass().add("profil-icone");

        Label titre = new Label(nom);
        titre.getStyleClass().add("profil-titre");
        titre.setWrapText(true);

        Label texte = new Label(description);
        texte.getStyleClass().add("profil-description");
        texte.setWrapText(true);

        // permet au texte de prendre l'espace disponible entre l'icône et la flèche.
        VBox informations = new VBox(4, titre, texte);
        informations.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(informations, Priority.ALWAYS);

        Label fleche = new Label("›");
        fleche.getStyleClass().add("profil-fleche");

        HBox ligne = new HBox(12, blocIcone, informations, fleche);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.setPrefWidth(300);

        Button b = new Button();
        b.getStyleClass().add("profil-bouton");
        b.setGraphic(ligne);
        b.setPrefSize(340, 84);
        b.setMaxWidth(340);

        // fournit le nom du profil aux lecteurs d'écran.
        b.setAccessibleText(nom);

        return b;
    }

    // affiche le nouvel écran dans la fenêtre principale avec le même style CSS.
    @Override
    public void afficher(VBox contenu) {
        Scene scene = new Scene(contenu, 430, 760);
        scene.getStylesheets().add(Main.class.getResource("style.css").toExternalForm());
        stage.setScene(scene);
    }

    // enregistre les données du contrôleur et renvoie le résultat de la sauvegarde.
    @Override
    public boolean enregistrerDonnees() {
        try {
            Sauvegarde.enregistrer(controller, fichier);
            return true;
        } catch (IOException e) {
            Alert alerte = new Alert(Alert.AlertType.ERROR);
            alerte.setContentText("Erreur lors de la sauvegarde.");
            alerte.showAndWait();
            return false;
        }
    }

    // lance JavaFX, qui appelle ensuite la méthode start.
    public static void main(String[] args) {
        launch(args);
    }
}