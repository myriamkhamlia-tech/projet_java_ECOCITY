package ecocity.service;

import ecocity.model.*;
import java.util.ArrayList;
import java.time.LocalDateTime;

public interface IGestionParking {

    ArrayList<Parking> getParkings();

    ArrayList<Parking> chercher(
            double latitude, double longitude);

    Reservation reserver(
            Utilisateur u,
            Parking p,
            Place place,
            LocalDateTime arrivee,
            int duree,
            Paiement paiement);

    void modifierTarif(
            Utilisateur u,
            Parking p,
            int tarif);
}