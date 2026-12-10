
package ecocity.model;

public class Gestionnaire extends Agent {

    private String parking;


    public Gestionnaire(String nom, String telephone,
                        String motDePasse, String parking) {

        super(nom, telephone, motDePasse);

        this.parking = parking;
    }


    public String getParking() {

        return parking;
    }


    @Override
    public String getRole() {

        return "Gestionnaire";
    }

}
