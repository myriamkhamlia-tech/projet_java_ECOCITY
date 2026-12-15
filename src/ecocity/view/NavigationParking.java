package ecocity.view;

import javafx.scene.layout.VBox;

public interface NavigationParking {
    void afficher(VBox contenu);
    void deconnexion();
    boolean enregistrerDonnees();
    void ouvrirLien(String url);
    void retourCitoyen();
    void ouvrirTickets();
    void ouvrirGestionnaire();
}
