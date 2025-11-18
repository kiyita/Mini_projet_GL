package GL;

public class Reservation {
    final int num_reservation;
    String statut;
    Circuit cirucit;
    Client Client;

    public Reservation(int num_reservation, String statut, Circuit cirucit) {
        this.num_reservation = num_reservation;
        this.statut = statut;
        this.cirucit = cirucit;
    }

    //SETTERS

    public void setCirucit(Circuit cirucit) {
        this.cirucit = cirucit;
    }

    public void setClient(Client client) {
        Client = client;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
    //GETTERS


    public Circuit getCirucit() {
        return cirucit;
    }

    public Client getClient() {
        return Client;
    }

    public int getNum_reservation() {
        return num_reservation;
    }

    public String getStatut() {
        return statut;
    }
}
