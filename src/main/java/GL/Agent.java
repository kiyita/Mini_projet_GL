package GL;

public class Agent extends Personne {

    final int id_client;

    //CONSTRUCTEURS

    public Agent(int id_client, String nom, String prenom, String adresse, int telephone, String mdp) {
        super(nom, prenom, adresse, telephone, mdp);
        this.id_client = id_client;
    }

    //SETTERS

    void setNomAgent(String nom) {
        setNom(nom);
    }

    void setPrenomAgent(String prenom) {
        setPrenom(prenom);
    }

    void setAdresseAgent(String adresse) {
        setAdresse(adresse);
    }

    void setTelephoneAgent(int telephone) {
        setTelephone(telephone);
    }

    void setMdpAgent(String mdp) {
        setMdp(mdp);
    }
}

    //GETTERS

    public int getId_client() {
        return id_client;
    }



    //METHODES

    @Override
    public String toString() {
        return "Agent{" +
                "id_client=" + id_client +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", adresse='" + adresse + '\'' +
                ", telephone=" + telephone +
                ", mdp='" + mdp + '\'' +
                '}';
    }
}

