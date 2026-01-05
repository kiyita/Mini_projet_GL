package model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HotelTest {

    Hotel h1;
    @BeforeEach
    void setUp() {
        h1 = new Hotel("nom", "adresse", 1);
    }

    @Test
    void getNom() {
        String test = h1.getNomVille();
        assertEquals("nom", test);
    }

    @Test
    void getAdresse() {
        String test = h1.getNomHotel();
        assertEquals("adresse", test);
    }

    @Test
    void getNb_etoiles() {
        int test = h1.getNb_etoiles();
        assertEquals(1, test);
    }

    @Test
    void setNom() {
        h1.setNomVille("nom2");
        assertEquals("nom2", h1.getNomVille());
    }

    @Test
    void setAdresse() {
        h1.setNomHotel("adresse2");
        assertEquals("adresse2", h1.getNomHotel());
    }

    @Test
    void setNb_etoiles() {
        h1.setNb_etoiles(2);
        assertEquals(2, h1.getNb_etoiles());
    }

    @Test
    void testToString() {
        String test = h1.toString();
        String chaine = "Hotel{" +
                "nom='" + "nom" + '\'' +
                ", nom_hotel='" + "adresse" + '\'' +
                ", nb_etoiles=" + 1 +
                '}';
        assertEquals(chaine, test);
    }

    @Test
    void testEquals() {
        Hotel h2 = new Hotel("nom", "adresse", 1);
        Hotel h3 = new Hotel("nom2", "adresse", 1);
        assert(h1.equals(h2));
        assert(!(h1.equals(h3)));
        assert(h1.equals(h1));
    }

    @Test
    void testHashCode() {
        Hotel h2 = new Hotel("nom", "adresse", 1);
        Hotel h3 = new Hotel("nom2", "adresse", 1);
        assertEquals(h1.hashCode(), h2.hashCode());
        assertNotEquals(h1.hashCode(), h3.hashCode());
    }
}