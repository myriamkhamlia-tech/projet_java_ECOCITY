
package ecocity.model;

import java.io.Serializable;

public abstract class Utilisateur implements Serializable {

    private String nom;
    private String telephone;
    private String motDePasse;


    public Utilisateur(String nom, String telephone, String motDePasse) {

        this.nom = nom;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
    }


    public String getNom() {
        return nom;
    }


    public String getTelephone() {
        return telephone;
    }


    public boolean verifierMotDePasse(String motDePasse) {

        return this.motDePasse.equals(motDePasse);
    }


    public abstract String getRole();

}
