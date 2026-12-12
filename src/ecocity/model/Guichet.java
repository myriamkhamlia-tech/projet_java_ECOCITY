
package ecocity.model;

public class Guichet implements Paiement {

    private boolean paiementConfirme;

    public Guichet() {
        this.paiementConfirme = false;
    }

    @Override
    public boolean payer() {
        return paiementConfirme;
    }

    @Override
    public String getNom() {
        return "Paiement au guichet";
    }

    public void confirmerPaiement() {
        paiementConfirme = true;
    }

    public boolean isPaiementConfirme() {
        return paiementConfirme;
    }
}
