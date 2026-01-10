package model;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe modèle pour les reservations
 */
public class Reservation {
    final int num_reservation;
    boolean statut;
    Circuit circuit;
    Client client;
    final LocalDateTime date_reservation;

    /**
     *
     * @param num_reservation
     * @param statut
     * @param circuit
     * @param client
     */
    public Reservation(int num_reservation, boolean statut, Circuit circuit, Client client) {
        this.num_reservation = num_reservation;
        this.statut = statut;
        this.circuit = circuit;
        this.client = client;
        date_reservation = LocalDateTime.now();
    }

    /**
     *
     * @param num_reservation
     * @param statut
     * @param circuit
     * @param client
     * @param date_reservation
     */
    public Reservation(int num_reservation, boolean statut, Circuit circuit, Client client, LocalDate date_reservation) {
        this.num_reservation = num_reservation;
        this.statut = statut;
        this.circuit = circuit;
        this.client = client;
        this.date_reservation = date_reservation.atStartOfDay();
    }

    //SETTERS

    /**
     *
     * @param circuit
     */
    public void setCircuit(Circuit circuit) {
        this.circuit = circuit;
    }

    /**
     *
     * @param client
     */
    public void setClient(Client client) {
        this.client = client;
    }

    /**
     *
     * @param statut
     */
    public void setStatut(boolean statut) {
        this.statut = statut;
    }
    //GETTERS

    /**
     *
     * @return
     */
    public Circuit getCircuit() {
        return circuit;
    }

    /**
     *
     * @return
     */
    public Client getClient() {
        return client;
    }

    /**
     *
     * @return
     */
    public int getNum_reservation() {
        return num_reservation;
    }

    /**
     *
     * @return
     */
    public boolean getStatut() {
        return statut;
    }

    /**
     *
     * @return
     */
    public LocalDateTime getDate_reservation() {return date_reservation;}

    //METHODES

    /**
     *
     * @return
     */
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

    /**
     *
     * @param o   the reference object with which to compare.
     * @return
     */
    @Override
    public boolean equals(Object o) {//on ne teste pas la date de la reservation
        if (!(o instanceof Reservation that)) return false;
        return num_reservation == that.num_reservation && Objects.equals(statut, that.statut) && Objects.equals(circuit, that.circuit) && Objects.equals(client, that.client) ;
    }

    /**
     *
     * @return
     */
    @Override
    public int hashCode() {//on ne teste pas la date de la reservation

        return Objects.hash(num_reservation, statut, circuit, client);
    }
}
