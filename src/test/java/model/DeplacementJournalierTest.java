package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;


class DeplacementJournalierTest {

    private DeplacementJournalier deplacement;
    private Ville villeDepart;
    private Ville villeArrivee;
    private LocalDateTime dateDepart;
    private LocalDateTime dateArrivee;

    @BeforeEach
    void setUp() {
        Hotel hotel1 = new Hotel("hotelLyon", "enssat", 2);
        Hotel hotel2 = new Hotel("hotelToulon", "enssat", 3);
        villeDepart = new Ville("France", hotel1, "Lyon");
        villeArrivee = new Ville("France", hotel2, "Toulon");
        dateDepart = LocalDateTime.of(2025, 12, 1, 10, 0);
        dateArrivee = LocalDateTime.of(2025, 12, 1, 18, 0);
        deplacement = new DeplacementJournalier(1, 1, dateDepart, dateArrivee, villeDepart, villeArrivee);
    }

    @Test
    void setId_journee() {
        deplacement.setId_journee(2);
        assertEquals(2, deplacement.getId_journee());
    }

    @Test
    void setNum_journee() {
        deplacement.setNum_journee(5);
        assertEquals(5, deplacement.getNum_journee());
    }

    @Test
    void setDate_arrivee() {
        LocalDateTime nouvelleDate = LocalDateTime.of(2025, 12, 1, 20, 0);
        deplacement.setDate_arrivee(nouvelleDate);
        assertEquals(nouvelleDate, deplacement.getDate_arrivee());
    }

    @Test
    void setDate_depart() {
        LocalDateTime nouvelleDate = LocalDateTime.of(2025, 12, 1, 8, 0);
        deplacement.setDate_depart(nouvelleDate);
        assertEquals(nouvelleDate, deplacement.getDate_depart());
    }

    @Test
    void setVille_arrivee() {
        Hotel hotelMarseille = new Hotel("hotelMarseille", "enssat", 4);
        Ville nouvelleVille = new Ville("France", hotelMarseille, "Marseille");
        deplacement.setVille_arrivee(nouvelleVille);
        assertEquals(nouvelleVille, deplacement.getVille_arrivee());
    }

    @Test
    void setVille_depart() {
        Hotel hotelParis = new Hotel("hotelParis", "enssat", 5);
        Ville nouvelleVille = new Ville("France", hotelParis, "Paris");
        deplacement.setVille_depart(nouvelleVille);
        assertEquals(nouvelleVille, deplacement.getVille_depart());
    }

    @Test
    void getId_journee() {
        assertEquals(1, deplacement.getId_journee());
    }

    @Test
    void getNum_journee() {
        assertEquals(1, deplacement.getNum_journee());
    }

    @Test
    void getDate_arrivee() {
        assertEquals(dateArrivee, deplacement.getDate_arrivee());
    }

    @Test
    void getDate_depart() {
        assertEquals(dateDepart, deplacement.getDate_depart());
    }

    @Test
    void getVille_arrivee() {
        assertEquals(villeArrivee, deplacement.getVille_arrivee());
    }

    @Test
    void getVille_depart() {
        assertEquals(villeDepart, deplacement.getVille_depart());
    }

    @Test
    void testToString() {
        String expected = "DeplacementJournalier{" +
                "id_journee=" + 1 +
                ", num_journee=" + 1 +
                ", date_depart=" + dateDepart +
                ", date_arrivee=" + dateArrivee +
                ", ville_depart=" + villeDepart +
                ", ville_arrivee=" + villeArrivee +
                '}';
        System.out.println(expected);
        System.out.println(deplacement.toString());
        assertEquals(expected, deplacement.toString());
    }

    @Test
    void testEquals() {
        DeplacementJournalier deplacement2 = new DeplacementJournalier(1, 1, dateDepart, dateArrivee, villeDepart, villeArrivee);
        DeplacementJournalier deplacement3 = new DeplacementJournalier(2, 1, dateDepart, dateArrivee, villeDepart, villeArrivee);
        
        assertEquals(deplacement, deplacement2);
        assertNotEquals(deplacement, deplacement3);
        assertNotEquals(null, deplacement);
        assertNotEquals(new Object(), deplacement);
    }

    @Test
    void testHashCode() {
        DeplacementJournalier deplacement2 = new DeplacementJournalier(1, 1, dateDepart, dateArrivee, villeDepart, villeArrivee);
        assertEquals(deplacement.hashCode(), deplacement2.hashCode());
    }
}