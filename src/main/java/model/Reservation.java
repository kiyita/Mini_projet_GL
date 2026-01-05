package model;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.Objects;

public class Reservation {
    final int num_reservation;
    boolean statut;
    Circuit circuit;
    Client client;
    final LocalDateTime date_reservation;

    public Reservation(int num_reservation, boolean statut, Circuit circuit, Client client) {
        this.num_reservation = num_reservation;
        this.statut = statut;
        this.circuit = circuit;
        this.client = client;
        date_reservation = LocalDateTime.now();
    }

    public Reservation(int num_reservation, boolean statut, Circuit circuit, Client client, LocalDateTime date_reservation) {
        this.num_reservation = num_reservation;
        this.statut = statut;
        this.circuit = circuit;
        this.client = client;
        this.date_reservation = date_reservation;
    }

    public Reservation(int num_reservation, boolean statut, Circuit circuit, Client client, LocalDate date_reservation) {
        this.num_reservation = num_reservation;
        this.statut = statut;
        this.circuit = circuit;
        this.client = client;
        this.date_reservation = date_reservation.atStartOfDay();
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

    public LocalDateTime getDate_reservation() {return date_reservation;}

    //METHODES


    @Override
    public String toString() {
        return "Reservation{" +
                "num_reservation=" + num_reservation +
                ", statut='" + statut + '\'' +
                ", circuit=" + circuit +
                ", client=" + client +
                ", dateReservation=" + date_reservation +
                '}';
    }

    @Override
    public boolean equals(Object o) {//on ne teste pas la date de la reservation
        if (!(o instanceof Reservation that)) return false;
        return num_reservation == that.num_reservation && Objects.equals(statut, that.statut) && Objects.equals(circuit, that.circuit) && Objects.equals(client, that.client) ;
    }

    @Override
    public int hashCode() {//on ne teste pas la date de la reservation

        return Objects.hash(num_reservation, statut, circuit, client);
    }
}
