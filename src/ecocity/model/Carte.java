
package ecocity.model;

public class Carte implements Paiement {

    private boolean paiementEffectue;

    public Carte() {
        this.paiementEffectue = false;
    }

    @Override
    public boolean payer() {
        paiementEffectue = true;
        return true;
    }

    @Override
    public String getNom() {
        return "Carte bancaire";
    }

    public boolean isPaiementEffectue() {
        return paiementEffectue;
    }
}
