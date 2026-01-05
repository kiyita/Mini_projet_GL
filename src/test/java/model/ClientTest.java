package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    Client c1;

    @BeforeEach
    void setUp() {
        c1 = new Client("c1","nom","prenom","adresse",6,"mdp");
    }


    @Test
    void getId_client() {
        String test = c1.getId_client();
        assertEquals("c1", test);
    }



    @Test
    void testEquals() {
        Client c2 = new Client("c1","nom","prenom","adresse",6,"mdp");
        Client c3 = new Client("c3","nom","prenom","adresse",6,"mdp");
        assert(c1.equals(c2) && !(c1.equals(c3)) && c1.equals(c1));
    }

    @Test
    void testHashCode() {
        Client c2 = new Client("c1","nom","prenom","adresse",6,"mdp");
        Client c3 = new Client("c3","nom","prenom","adresse",6,"mdp");
        assert(c1.hashCode() == c2.hashCode() && !(c1.hashCode() == c3.hashCode()));
    }

    @Test
    void testToString() {
        String chaine = "Client{" +
                "id_client=" + "c1" +
                ", nom='" + "nom" + '\'' +
                ", prenom='" + "prenom" + '\'' +
                ", adresse='" + "adresse" + '\'' +
                ", telephone=" + 6 +
                ", mdp='" + Personne.encrytper("mdp") + '\'' +
                '}';
        String test = c1.toString();
        assertEquals(test,chaine);
    }
}