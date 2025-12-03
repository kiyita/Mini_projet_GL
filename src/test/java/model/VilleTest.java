package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VilleTest {

    Ville v1;
    Hotel h1;

    @BeforeEach
    void setUp() {
        h1 = new Hotel("nom hotel", "adresse", 2);
        v1=new Ville("pays", h1, "nom");
    }


    @Test
    void getPays() {
        String test = v1.getPays();
        assertEquals("pays", test);
    }

    @Test
    void getHotel() {
        Hotel test = v1.getHotel();
        assertEquals(h1, test);
    }


    @Test
    void setPays() {
        v1.setPays("pays2");
        assertEquals("pays2", v1.getPays());
    }

    @Test
    void setHotel() {
        Hotel h2 = new Hotel("nom hotel2", "adresse", 2);
        v1.setHotel(h2);
        assertEquals(h2, v1.getHotel());
    }



    @Test
    void testToString() {
        String chaine = "Ville{" +
                "pays='" + v1.getPays() + '\'' +
                ", hotel='" + h1 + '\'' +
                ", nom='" + v1.getNom() + '\'' +
                '}';
        String test = v1.toString();
        assertEquals(chaine, test);
    }

    @Test
    void testEquals() {
        Ville v2 = new Ville("pays", h1, "nom");
        Ville v3 = new Ville("pays2", h1, "nom2");
        assert(v1.equals(v2));
        assert((v1.equals(v1)));
        assert(!(v1.equals(v3)));
    }

    @Test
    void testHashCode() {
        Ville v2 = new Ville("pays", h1, "nom");
        Ville v3 = new Ville("pays2", h1, "nom2");
        assert(v1.hashCode() == v2.hashCode());
        assert(v1.hashCode() != v3.hashCode());
    }
}