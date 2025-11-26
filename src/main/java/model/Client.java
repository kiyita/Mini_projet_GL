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

    void setNomClient(String nom) {
        setNom(nom);
    }

    void setPrenomClient(String prenom) {
        setPrenom(prenom);
    }

    void setAdresseClient(String adresse) {
        setAdresse(adresse);
    }

    void setTelephoneClient(int telephone) {
        setTelephone(telephone);
    }

    void setMdpClient(String mdp) {
        setMdp(mdp);
    }

    //GETTERS

    public String getId_client() {
        return id_client;
    }

    //METHODES


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Client client)) return false;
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

