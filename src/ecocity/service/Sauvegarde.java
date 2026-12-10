package ecocity.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.IOException;

import ecocity.controller.ParkingController;

public class Sauvegarde {


 // enregistrer les donnees dans un fichier

    public static void enregistrer(
            ParkingController controller, File fichier)
            throws IOException {

        try (ObjectOutputStream sortie =
                new ObjectOutputStream(
                        new FileOutputStream(fichier))) {

            sortie.writeObject(controller);
        }
    }


 // recuperer les donnees enregistrees

    public static ParkingController charger(File fichier)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream entree =
                new ObjectInputStream(
                        new FileInputStream(fichier))) {

            return (ParkingController) entree.readObject();
        }
    }

}