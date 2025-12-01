package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VilleTest {

    Ville v1;

    @BeforeEach
    void setUp() {
        v1=new Ville("pays", "hotel");
    }


    @Test
    void getPays() {
        String test = v1.getPays();
        assertEquals("pays", test);
    }

    @Test
    void getHotel() {
        String test = v1.getHotel();
        assertEquals("hotel", test);
    }


    @Test
    void setPays() {
        v1.setPays("pays2");
        assertEquals("pays2", v1.getPays());
    }

    @Test
    void setHotel() {
        v1.setHotel("hotel2");
        assertEquals("hotel2", v1.getHotel());
    }



    @Test
    void testToString() {
        String chaine = "Ville{" +
                "pays='" + "pays" + '\'' +
                ", hotel='" + "hotel" + '\'' +
                '}';
        String test = v1.toString();
        assertEquals(chaine, test);
    }

    @Test
    void testEquals() {
        Ville v2 = new Ville("pays", "hotel");
        Ville v3 = new Ville("pays2", "hotel");
        assert(v1.equals(v3));
        assert((v1.equals(v1)));
        assert(!(v1.equals(v3)));
    }

    @Test
    void testHashCode() {
        Ville v2 = new Ville("pays", "hotel");
        Ville v3 = new Ville("pays2", "hotel");
        assert(v1.hashCode() == v2.hashCode());
        assert(v1.hashCode() != v3.hashCode());
    }
}