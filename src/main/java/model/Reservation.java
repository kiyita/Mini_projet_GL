package model;

import java.util.Objects;

public class Reservation {
    final int num_reservation;
    boolean statut;
    Circuit circuit;
    Client Client;

    public Reservation(int num_reservation, boolean statut, Circuit cirucit) {
        this.num_reservation = num_reservation;
        this.statut = statut;
        this.circuit = cirucit;
    }

    //SETTERS

    public void setCirucit(Circuit circuit) {
        this.circuit = circuit;
    }

    public void setClient(Client client) {
        Client = client;
    }

    public void setStatut(boolean statut) {
        this.statut = statut;
    }
    //GETTERS


    public Circuit getCirucit() {
        return circuit;
    }

    public Client getClient() {
        return Client;
    }

    public int getNum_reservation() {
        return num_reservation;
    }

    public boolean getStatut() {
        return statut;
    }

    //METHODES


    @Override
    public String toString() {
        return "Reservation{" +
                "num_reservation=" + num_reservation +
                ", statut='" + statut + '\'' +
                ", cirucit=" + circuit +
                ", Client=" + Client +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Reservation that)) return false;
        return num_reservation == that.num_reservation && Objects.equals(statut, that.statut) && Objects.equals(circuit, that.circuit) && Objects.equals(Client, that.Client);
    }

    @Override
    public int hashCode() {
        return Objects.hash(num_reservation, statut, circuit, Client);
    }
}
