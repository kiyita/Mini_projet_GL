package model;

import java.util.Objects;

public class Reservation {
    final int num_reservation;
    boolean statut;
    Circuit circuit;
    Client client;

    public Reservation(int num_reservation, boolean statut, Circuit circuit) {
        this.num_reservation = num_reservation;
        this.statut = statut;
        this.circuit = circuit;
    }

    //SETTERS

    public void setCircuit(Circuit circuit) {
        this.circuit = circuit;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setStatut(boolean statut) {
        this.statut = statut;
    }
    //GETTERS


    public Circuit getCircuit() {
        return circuit;
    }

    public Client getClient() {
        return client;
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
                ", circuit=" + circuit +
                ", client=" + client +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Reservation that)) return false;
        return num_reservation == that.num_reservation && Objects.equals(statut, that.statut) && Objects.equals(circuit, that.circuit) && Objects.equals(client, that.client);
    }

    @Override
    public int hashCode() {
        return Objects.hash(num_reservation, statut, circuit, client);
    }
}
