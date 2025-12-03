package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CircuitTest {

    private Circuit circuit;
    private Ville villeDepart;
    private Ville villeArrivee;
    private ArrayList<DeplacementJournalier> deplacements;
    private Hotel hotel1;
    private Hotel hotel2;
    private LocalDateTime dateDepart;
    private LocalDateTime dateArrivee;

    @BeforeEach
    void setUp() {
        hotel1 = new Hotel("hotelLyon", "enssat", 2);
        hotel2 = new Hotel("hotelToulon", "enssat", 3);
        villeDepart = new Ville("France", hotel1, "Lyon");
        villeArrivee = new Ville("France", hotel2, "Toulon");
        deplacements = new ArrayList<>();
        dateDepart = LocalDateTime.of(2025, 12, 1, 10, 0);
        dateArrivee = LocalDateTime.of(2025, 12, 10, 10, 0);
        circuit = new Circuit(1, villeDepart, villeArrivee, 30, deplacements, dateDepart, dateArrivee, 50);
    }

    @Test
    void setVille_depart() {
        hotel1 = new Hotel("hotelMarseille", "enssat", 2);
        Ville nouvelleVille = new Ville("France",  hotel1, "Marseille");
        circuit.setVille_depart(nouvelleVille);
        assertEquals(nouvelleVille, circuit.getVille_depart());
    }

    @Test
    void setVille_arrivee() {
        hotel2 = new Hotel("hotelToulouse", "enssat", 3);
        Ville nouvelleVille = new Ville("France", hotel2, "Toulouse");
        circuit.setVille_arrivee(nouvelleVille);
        assertEquals(nouvelleVille, circuit.getVille_arrivee());
    }

    @Test
    void setNb_place() {
        circuit.setNb_place(50);
        assertEquals(50, circuit.getNb_place());
    }

    @Test
    void setSuite_deplacements() {
        ArrayList<DeplacementJournalier> nouveauxDeplacements = new ArrayList<>();
        DeplacementJournalier deplacement = new DeplacementJournalier(1, 1, dateDepart, dateArrivee, villeDepart, villeArrivee);
        nouveauxDeplacements.add(deplacement);
        circuit.setSuite_deplacements(nouveauxDeplacements);
        assertEquals(nouveauxDeplacements, circuit.getSuite_deplacements());
        assertEquals(1, circuit.getSuite_deplacements().size());
    }

    @Test
    void setDate_depart() {
        LocalDateTime nouvelleDate = LocalDateTime.of(2025, 12, 15, 12, 0);
        circuit.setDate_depart(nouvelleDate);
        assertEquals(nouvelleDate, circuit.getDate_depart());
    }

    @Test
    void setDate_arrivee() {
        LocalDateTime nouvelleDate = LocalDateTime.of(2025, 12, 20, 12, 0);
        circuit.setDate_arrivee(nouvelleDate);
        assertEquals(nouvelleDate, circuit.getDate_arrivee());
    }

    @Test
    void getVille_depart() {
        assertEquals(villeDepart, circuit.getVille_depart());
    }

    @Test
    void getVille_arrivee() {
        assertEquals(villeArrivee, circuit.getVille_arrivee());
    }

    @Test
    void getNb_place() {
        assertEquals(30, circuit.getNb_place());
    }

    @Test
    void getSuite_deplacements() {
        assertEquals(deplacements, circuit.getSuite_deplacements());
    }

    @Test
    void getDate_depart() {
        assertEquals(dateDepart, circuit.getDate_depart());
    }

    @Test
    void getDate_arrivee() {
        assertEquals(dateArrivee, circuit.getDate_arrivee());
    }

    @Test
    void testToString() {
        String expected = "Circuit{" +
                "id_circuit=" + circuit.id_circuit +
                "ville_depart=" + circuit.ville_depart +
                ", ville_arrivee=" + circuit.ville_arrivee +
                ", nb_place=" + circuit.nb_place +
                ", suite_deplacements=" + circuit.suite_deplacements +
                ", date_depart=" + circuit.date_depart +
                ", date_arrivee=" + circuit.date_arrivee +
                ", prix_personne=" + circuit.prix_personne +
                '}';
        assertEquals(expected, circuit.toString());
    }

    @Test
    void testEquals() {
        Circuit circuit2 = new Circuit(1, villeDepart, villeArrivee, 30, deplacements, dateDepart, dateArrivee, 50);
        Circuit circuit3 = new Circuit(1, villeDepart, villeArrivee, 20, deplacements, dateDepart, dateArrivee, 50);
        
        assertEquals(circuit, circuit2);
        assertNotEquals(circuit, circuit3);
        assertNotEquals(null, circuit);
        assertNotEquals(new Object(), circuit);
    }

    @Test
    void testHashCode() {
        Circuit circuit2 = new Circuit(1, villeDepart, villeArrivee, 30, deplacements, dateDepart, dateArrivee,50);
        assertEquals(circuit.hashCode(), circuit2.hashCode());
    }
}