package ecocity.view;

import java.time.LocalDateTime;

import javafx.scene.layout.VBox;

public interface NavigationZones {
	 void afficher(VBox contenu);

	    void deconnexion();

	    boolean enregistrerDonnees();

	    void ouvrirLien(String url);

	    void ouvrirParkings(double latitude,
	            double longitude,
	            LocalDateTime arrivee,
	            int minutes);

	    void ouvrirTickets();

	    VBox stationnementActif();

}
