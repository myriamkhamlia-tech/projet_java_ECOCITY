package ecocity.model;

import java.io.Serializable;

public interface Paiement extends Serializable {

    boolean payer();

    String getNom();

}
