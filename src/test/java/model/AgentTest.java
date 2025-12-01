package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AgentTest {

    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent("A001", "Dupont", "Jean", "123 Rue Example", 123456789, "password123");
    }

    @Test
    void setNomAgent() {
        agent.setNomAgent("Martin");
        assertEquals("Martin", agent.getNom());
    }

    @Test
    void setPrenomAgent() {
        agent.setPrenomAgent("Pierre");
        assertEquals("Pierre", agent.getPrenom());
    }

    @Test
    void setAdresseAgent() {
        agent.setAdresseAgent("456 Avenue Test");
        assertEquals("456 Avenue Test", agent.getAdresse());
    }

    @Test
    void setTelephoneAgent() {
        agent.setTelephoneAgent(987654321);
        assertEquals(987654321, agent.getTelephone());
    }

    @Test
    void setMdpAgent() {
        agent.setMdpAgent("newPassword");
        assertEquals("newPassword", agent.getMdp());
    }

    @Test
    void getId_agent() {
        assertEquals("A001", agent.getId_agent());
    }

    @Test
    void testEquals() {
        Agent agent2 = new Agent("A001", "Dupont", "Jean", "123 Rue Example", 123456789, "password123");
        Agent agent3 = new Agent("A002", "Dupont", "Jean", "123 Rue Example", 123456789, "password123");
        
        assertEquals(agent, agent2);
        assertNotEquals(agent, agent3);
        assertNotEquals(null, agent);
        assertNotEquals(new Object(), agent);
    }

    @Test
    void testHashCode() {
        Agent agent2 = new Agent("A001", "Dupont", "Jean", "123 Rue Example", 123456789, "password123");
        assertEquals(agent.hashCode(), agent2.hashCode());
    }

    @Test
    void testToString() {
        String expected = "Agent{id_agent=A001, nom='Dupont', prenom='Jean', adresse='123 Rue Example', telephone=123456789, mdp='password123'}";
        assertEquals(expected, agent.toString());
    }
}