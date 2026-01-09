package model;

import java.util.Objects;

public class Client extends Personne {

    final String id_client;

    //CONSTRUCTEURS

    public Client(String id_client, String nom, String prenom, String adresse, int telephone, String mdp) {
        super(nom, prenom, adresse, telephone, mdp);
        this.id_client = id_client;
    }

    //SETTERS
    //pas de setters, car l'id ne peut pas changer et les autres attributs ont leurs setters dans Personne la classe mere

    //GETTERS

    public String getId_client() {
        return id_client;
    }

    //METHODES


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Client)) return false;
        Client client = (Client) o;
        if (!super.equals(o)) return false;
        return id_client == client.id_client;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id_client);
    }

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

