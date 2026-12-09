package ecocity.model;

public class Citoyen extends Utilisateur {

    private String matricule;


    public Citoyen(String nom, String telephone,
                   String motDePasse, String matricule) {

        super(nom, telephone, motDePasse);

        this.matricule = matricule;
    }


    public String getMatricule() {

        return matricule;
    }


    @Override
    public String getRole() {

        return "Citoyen";
    }

}
