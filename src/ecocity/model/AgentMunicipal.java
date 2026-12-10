package ecocity.model;

public class AgentMunicipal extends Agent {

    public AgentMunicipal(String nom, String telephone,
                          String motDePasse) {

        super(nom, telephone, motDePasse);
    }


    @Override
    public String getRole() {

        return "Baladiya";
    }

}
