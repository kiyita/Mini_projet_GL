package model;

import java.util.Objects;

public class Client extends Personne {

    final String id_client;

    //CONSTRUCTEURS

    /**
     *
     * @param id_client
     * @param nom
     * @param prenom
     * @param adresse
     * @param telephone
     * @param mdp
     */
    public Client(String id_client, String nom, String prenom, String adresse, int telephone, String mdp) {
        super(nom, prenom, adresse, telephone, mdp);
        this.id_client = id_client;
    }

    //SETTERS
    //pas de setters, car l'id ne peut pas changer et les autres attributs ont leurs setters dans Personne la classe mere

    //GETTERS

    /**
     *
     * @return
     */
    public String getId_client() {
        return id_client;
    }

    //METHODES

    /**
     *
     * @param o   the reference object with which to compare.
     * @return
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Client client)) return false;
        if (!super.equals(o)) return false;
        return id_client == client.id_client;
    }

    /**
     *
     * @return
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id_client);
    }

    /**
     *
     * @return
     */
    @Override
    public String toString() {
        return "Client{" +
                "id_client=" + id_client +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", adresse='" + adresse + '\'' +
                ", telephone=" + telephone +
                ", mdp='" + mdp + '\'' +
                '}';
    }
}

