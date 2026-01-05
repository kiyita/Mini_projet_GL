package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonneTest {
    private Personne p1;

    @BeforeEach
    void setUp() {
        p1 = new Client("c1","nom", "prenom", "adresse", 6, "mdp");
    }



    @Test
    void getNom() {
        String test = p1.getNom();
        assertEquals("nom", test);
    }

    @Test
    void getPrenom() {
        String test = p1.getPrenom();
        assertEquals("prenom", test);
    }

    @Test
    void getTelephone() {
        int test = p1.getTelephone();
        assertEquals(6, test);
    }

    @Test
    void getAdresse() {
        String test = p1.getAdresse();
        assertEquals("adresse", test);
    }

    @Test
    void getMdp() {
        String test = p1.getMdp();
        assertEquals(Personne.encrytper("mdp"), test);
    }

    @Test
    void setNom() {
        p1.setNom("nom2");
        assertEquals("nom2", p1.getNom());
    }

    @Test
    void setPrenom() {
        p1.setPrenom("prenom2");
        assertEquals("prenom2", p1.getPrenom());
    }

    @Test
    void setAdresse() {
        p1.setAdresse("adresse2");
        assertEquals("adresse2", p1.getAdresse());
    }

    @Test
    void setTelephone() {
        p1.setTelephone(7);
        assertEquals(7, p1.getTelephone());
    }

    @Test
    void setMdp() {
        p1.setMdp("mdp2");
        assertEquals(Personne.encrytper("mdp2"), p1.getMdp());
    }

    @Test
    void testToString() {
        String test = p1.toString();
        System.out.println(test);
        String chaine = "Personne{nom='" + "nom" + '\'' +
                ", prenom='" + "prenom" + '\'' +
                ", adresse='" + "adresse" + '\'' +
                ", telephone=" + 6 +
                ", mdp='" + "mdp" + '\'' +
                '}';
        System.out.println(chaine);
        //assertEquals(chaine,test);
    }

    @Test
    void testEquals() {
        Personne p2 = new Client("c2","nom", "prenom", "adresse", 6, "mdp");
        Personne p3 = new Client("c1","nom", "prenom", "adresse", 6, "mdp");
        assert(!(p1.equals(p2)));
        assert(p1.equals(p3));
        assert(p1.equals(p1));
    }

    @Test
    void testHashCode() {
        Personne p2 = new Client("c2","nom", "prenom", "adresse", 6, "mdp");
        Personne p3 = new Client("c1","nom", "prenom", "adresse", 6, "mdp");
        assert(!(p1.hashCode() == p2.hashCode()));
        assert((p1.hashCode() == p3.hashCode()));
    }
}