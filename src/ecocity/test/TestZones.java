package ecocity.test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

import ecocity.model.Zone;
import ecocity.service.RechercheZone;

public class TestZones {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Zone z = new Zone("Rue des Fleurs", 36.803, 10.183, true,
                LocalTime.of(8, 0), LocalTime.of(18, 0), "Livraison");
        ArrayList<Zone> zones = new ArrayList<>();
        zones.add(z);
        System.out.println("Adresse connue : " +
                (RechercheZone.parAdresse(zones, "rue des fleurs") == z));
        System.out.println("Adresse inconnue : " +
                (RechercheZone.parAdresse(zones, "Rue inconnue") == null));
        System.out.println("Coordonnees proches : " +
                (RechercheZone.parCoordonnees(zones, 36.8031, 10.183) == z));
        System.out.println("Coordonnees eloignees : " +
                (RechercheZone.parCoordonnees(zones, 36.9, 10.2) == null));
        System.out.println("07h - 07h30 autorise : " +
                z.estAutorisee(LocalDateTime.of(2026,12,10,7,0),30));
        System.out.println("07h30 - 08h30 autorise : " +
                z.estAutorisee(LocalDateTime.of(2026,12,10,7,30),60));
        z.modifier(true, LocalTime.of(22,0), LocalTime.of(6,0), "Nuit");
        System.out.println("01h - 02h autorise : " +
                z.estAutorisee(LocalDateTime.of(2026,12,11,1,0),60));
        System.out.println("07h - 08h autorise : " +
                z.estAutorisee(LocalDateTime.of(2026,12,11,7,0),60));
        System.out.println("21h30 - 22h30 autorise : " +
        	    z.estAutorisee(LocalDateTime.of(2026,12,10,21,30),60));
        try {
            z.modifier(true, null, LocalTime.of(18, 0), "Test");
            System.out.println("Horaire null refuse : false");
        } catch (IllegalArgumentException e) {
            System.out.println("Horaire null refuse : true");
        }

	}

}
