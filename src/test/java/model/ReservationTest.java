package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    Circuit c1;
    Ville v1;
    Ville v2;
    Hotel h1;
    Hotel h2;
    ArrayList<DeplacementJournalier> deplacements;
    LocalDateTime dateArrivee;
    LocalDateTime dateDepart;
    Client iencli;

    Reservation r1;

    @BeforeEach
    void setUp() {
        h1 = new Hotel("nomhotel","adresse",1);
        h2 = new Hotel("nomhotel2","adresse2",1);
        v1 = new Ville("pays",h1,"nomville");
        v2 = new Ville("pays2",h2,"nomville2");
        dateDepart = LocalDateTime.of(2025, 12, 1, 10, 0);
        dateArrivee = LocalDateTime.of(2025, 12, 10, 10, 0);
        c1 = new Circuit(7,v1,v2,30,deplacements,dateDepart,dateArrivee,50);
        iencli = new Client("c01","nomclient","prenomclient","adresse",7855555,"mdp");

        r1 = new Reservation(1,true, c1,iencli);
    }

    @Test
    void getCircuit() {
        Circuit test = r1.getCircuit();
        assert(test.equals(c1));
    }

    @Test
    void getClient() {
        Client test= r1.getClient();
        assert(test.equals(iencli));
    }

    @Test
    void getNum_reservation() {
        int test =  r1.getNum_reservation();
        assert(test==1);
    }

    @Test
    void getStatut() {
        boolean test = r1.getStatut();
        assert(test==true);
    }

    @Test
    void setCircuit() {
        Hotel h3 = new Hotel("nomhotel", "adresse", 1);
        Hotel h4 = new Hotel("nomhotel2", "adresse2", 1);
        Ville v3 = new Ville("pays3", h3, "nomville");
        Ville v4 = new Ville("pays4", h4, "nomville2");
        Circuit c2 = new Circuit(2, v1, v2, 30, deplacements, dateDepart, dateArrivee, 50);
        r1.setCircuit(c2);
        assert (c2.equals(r1.getCircuit()));

    }

    @Test
    void setClient() {
        Client iencli2 = new Client("c02","nomclient2","prenomclient2","adresse",785,"mdp");
        r1.setClient(iencli2);
        assert (iencli2.equals(r1.getClient()));
    }

    @Test
    void setStatut() {
        r1.setStatut(false);
        assert (!(r1.getStatut()));
    }



    @Test
    void testToString() {
        String chaine = "Reservation{"+
                "num_reservation=" + 1 +
                ", statut='" + true + '\'' +
                ", circuit=" + c1 +
                ", client=" + iencli +
                ", dateReservation=" + r1.getDateReservation() +
                '}';
        assertEquals(chaine, r1.toString());
    }

    @Test
    void testEquals() {
        Hotel h3 = new Hotel("nomhotel", "adresse", 1);
        Hotel h4 = new Hotel("nomhotel2", "adresse2", 1);
        Ville v3 = new Ville("pays3", h3, "nomville");
        Ville v4 = new Ville("pays4", h4, "nomville2");
        Circuit c2 = new Circuit(2, v3, v4, 30, deplacements, dateDepart, dateArrivee, 50);
        Reservation r2 = new Reservation(2,true,c2,iencli);
        Reservation r3 = new Reservation(1,true,c1,iencli);
        assert(!(r1.equals(r2)));
        assert(r1.equals(r3));


    }

    @Test
    void testHashCode() {
        Reservation r3 = new Reservation(1,true,c1,iencli);
        int test = r3.hashCode();
        assert(test==r1.hashCode());
    }
}