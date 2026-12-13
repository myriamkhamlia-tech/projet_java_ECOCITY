package ecocity.test;

import java.util.ArrayList;

import ecocity.service.Geocodage;

public class TestGeocodage {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String adresse = Geocodage.rechercherRue(
                36.8008, 10.1815);

        System.out.println(
                "Adresse retrouvee : " + adresse);

        ArrayList<String> adresses =
                Geocodage.rechercherAdresses("L'Aouina");

        System.out.println(
                "Nombre de resultats : "
                + adresses.size());

        for (String a : adresses) {

            System.out.println(a);
        }
    }
}
		

		   