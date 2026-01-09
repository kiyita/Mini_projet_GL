package model;

import java.util.Objects;

public class Agent extends Personne {

    final String id_agent;

    //CONSTRUCTEURS

    public Agent(String id_agent, String nom, String prenom, String adresse, int telephone, String mdp) {
        super(nom, prenom, adresse, telephone, mdp);
        this.id_agent = id_agent;
    }

    //SETTERS
    //pas de setters, car l'id ne peut pas changer et les autres attributs ont leurs setters dans Personne la classe mere

    //GETTERS

    public String getId_agent() {
        return id_agent;
    }


    //METHODES


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Agent)) return false;
        Agent agent = (Agent) o;
        if (!super.equals(o)) return false;
        return id_agent == agent.id_agent;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id_agent);
    }

    @Override
    public String toString() {
        return "Agent{" +
                "id_agent=" + id_agent +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", adresse='" + adresse + '\'' +
                ", telephone=" + telephone +
                ", mdp='" + mdp + '\'' +
                '}';
    }
}

