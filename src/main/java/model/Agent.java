package model;

import java.util.Objects;

/**
 * Classe modèle pour les agents
 */
public class Agent extends Personne {

    final String id_agent;

    //CONSTRUCTEURS

    /**
     *
     * @param id_agent
     * @param nom
     * @param prenom
     * @param adresse
     * @param telephone
     * @param mdp
     */
    public Agent(String id_agent, String nom, String prenom, String adresse, int telephone, String mdp) {
        super(nom, prenom, adresse, telephone, mdp);
        this.id_agent = id_agent;
    }

    //SETTERS
    //pas de setters, car l'id ne peut pas changer et les autres attributs ont leurs setters dans Personne la classe mere

    //GETTERS

    /**
     *
     * @return
     */
    public String getId_agent() {
        return id_agent;
    }


    //METHODES

    /**
     *
     * @param o   the reference object with which to compare.
     * @return
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Agent agent)) return false;
        if (!super.equals(o)) return false;
        return id_agent == agent.id_agent;
    }

    /**
     *
     * @return
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id_agent);
    }

    /**
     *
     * @return
     */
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

