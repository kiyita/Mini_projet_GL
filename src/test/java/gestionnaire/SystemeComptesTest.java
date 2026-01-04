package gestionnaire;

import model.Agent;
import model.Client;
import model.Personne;
import model.Reservation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;


import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SystemeComptesTest {

    @Mock
    Connection co;

    @Mock
    PreparedStatement st;

    @Mock
    PreparedStatement st2;

    @Mock
    ResultSet rs;

    @Mock
    ResultSet rs2;

    //pour ne pas voir apparaitre des bouts de l'interface graphique
    @BeforeAll
    static void headless() {
        System.setProperty("java.awt.headless", "true");
    }




    @Test
    void connexionGUI() throws SQLException{

        //fonctionnalites de mockito
        when(co.prepareStatement(anyString())).thenReturn(st);
        //on cree un preparestatement avec une fausse connection et une string au pif

        when(st.executeQuery()).thenReturn(rs);
        //on renvoie le resultset, meme si en vrai ya aucune requete qui a ete faite

        when(rs.next()).thenReturn(true);
        //je veux que la (fausse) requete renvoie un truc, sinon je peux rien tester

        //on invente le resultat qu'on veut
        //on suppose que si on avait fait la (fausse) requete on aurait eu ca
        when(rs.getString("nom")).thenReturn("NOM");
        when(rs.getString("prenom")).thenReturn("PRENOM");
        when(rs.getString("adresse")).thenReturn("ADRESSE");
        when(rs.getInt("telephone")).thenReturn(666666);


        Personne p = SystemeComptes.connexionGUI("c001", "motdepasse", co);

        Personne p2 = SystemeComptes.connexionGUI("a4444", "jesuisagent", co);

        assertNotNull(p);
        assertNotNull(p2);
        assertInstanceOf(Client.class, p);
        assertInstanceOf(Agent.class, p2);
        assertEquals("NOM", p.getNom());
        assertEquals(666666, p2.getTelephone());
    }


    @Test
    void genererIdPersonne() throws SQLException {

        //fonctionnalites de mockito
        when(co.prepareStatement(anyString())).thenReturn(st);
        when(st.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);


        when(rs.getString("id_personne")).thenReturn("c102");

        String id1 = SystemeComptes.genererIdPersonne("c", co);

        String id2 = SystemeComptes.genererIdPersonne("a", co);

        //on verifie qu'on renvoie bien id existant + 1
        assertEquals("c103", id1);
        assertEquals("a103", id2);

    }

    @Test
    void inscriptionGUI() throws SQLException{

        //pour mock les appels aux methodes statiques de la classe SystemeCompte,
        // parce que inscriptionGUI appelle genererIdPersonne
        //mais je mock que les methode dont je donne l'alternative sinon appelle la vraie methode
        //meme si a priori ici, ya que genererIdPersonne qui est appelee mais pas grave
        try (MockedStatic<SystemeComptes> mocked = mockStatic(SystemeComptes.class, CALLS_REAL_METHODS)) {

            mocked.when(() -> SystemeComptes.genererIdPersonne("c", co)).thenReturn("c666");
            //parce que je veux choisir ce que va donner la fonction genererIdPersonne

            when(co.prepareStatement(anyString())).thenReturn(st);
            when(st.executeUpdate()).thenReturn(1);//c'est la ligne qui dit '1 row affected' en gros ca s'est bien passe

            //j'appelle la fonction que je veux tester avec ma fausse connection
            Personne p = SystemeComptes.inscriptionGUI("NOM", "PRENOM", "ADRESSE", 666666, "motdepasse", "c", co);


            assertNotNull(p);
            assertInstanceOf(Client.class, p);
            Client c = (Client) p;
            assertEquals("c666", c.getId_client());

            //on verifie en plus que la requete d'insert est a peu pres good avec ce qu'on veut
            verify(co).prepareStatement(startsWith("INSERT INTO personne"));
            verify(st).setString(1, "c666");
            verify(st).setString(2, "NOM");
            verify(st).setString(3, "PRENOM");
            verify(st).setString(4, "ADRESSE");
            verify(st).setInt(5, 666666);
            verify(st).executeUpdate();

        }



    }

    @Test
    void deconnexionGUI() {
        assert(SystemeComptes.deconnexionGUI());
    }

    @Test
    void afficherReservationsGUI() throws SQLException{

        when(co.prepareStatement(anyString())).thenReturn(st);
        when(st.executeQuery()).thenReturn(rs);

        //1 seule ligne de reservation pour ce test
        when(rs.next()).thenReturn(true, false);

        //on choisit ce qu'on a envie pour la reservation
        when(rs.getInt("id_reservation")).thenReturn(1);
        when(rs.getString("circuit")).thenReturn("1");
        when(rs.getDate("date_reservation")).thenReturn(java.sql.Date.valueOf("2025-12-12"));
        when(rs.getBoolean("statut")).thenReturn(true);
        when(rs.getString("ville_depart")).thenReturn("Paris");
        when(rs.getString("ville_arrivee")).thenReturn("Lyon");
        when(rs.getTimestamp("date_depart")).thenReturn(java.sql.Timestamp.valueOf("2026-01-01 10:00:00"));
        when(rs.getInt("prix_personne")).thenReturn(666);


        ArrayList<Reservation> liste_reservations = SystemeComptes.afficherReservationsGUI("c001", co);

        //verif sur la liste
        assertNotNull(liste_reservations);
        assertEquals(1, liste_reservations.size());
        //verif sur la reservation contenue dans la liste
        Reservation r = liste_reservations.getFirst();
        assertEquals(1, r.getNum_reservation());
        assertTrue(r.getStatut());
        assertEquals("c001", r.getClient().getId_client());
        assertEquals(666, r.getCircuit().getPrix_personne());

        //on verifie en plus que la requete select est a peu pres good et qu'elle a bien eu lieu
        verify(st).setString(1, "c001");
        verify(st).executeQuery();


    }

    @Test
    void moisGUI() {
        //pas de test unitaire possible
    }

    @Test
    void mois_en_entier(){
        assertEquals(0, SystemeComptes.mois_en_entier("0"));
        assertEquals(5, SystemeComptes.mois_en_entier("5"));
        assertEquals(12, SystemeComptes.mois_en_entier("12"));
        assertEquals(-1, SystemeComptes.mois_en_entier("-1"));
        assertEquals(-1, SystemeComptes.mois_en_entier("13"));
        assertEquals(-1, SystemeComptes.mois_en_entier("abc"));
    }

    @Test
    void anneeGUI() {
        //pas de test unitaire possible
    }

    @Test
    void annee_en_entier(){
        assertEquals(2025, SystemeComptes.annee_en_entier("2025",0));
        assertEquals(2025, SystemeComptes.annee_en_entier("2025",5));

        assertEquals(-2, SystemeComptes.annee_en_entier("0",12));
        assertEquals(-1, SystemeComptes.annee_en_entier("-66666",12));
        assertEquals(-3, SystemeComptes.annee_en_entier("HAHAHHAHAHAHAHAHAHA",12));

    }


    @Test
    void calculer_stats_utilisatorsGUI() {
        //c'est une demande a l'utilisateur donc on ne calcule  rien, on ne fait pas vraiment quelque chose dans le code
        //doc il n'y a que peu d'interet a tester cette fonction, ce qu'on testerait serait en fait les fonctions swing
        //que nous n'avons pas developpe nous meme
    }

    @Test
    void reservations_payees() throws SQLException{

        try{
            //on teste le cas ou on a choisi un mois et une annee


            //juste pour donner en parametre de la fonction qu'on teste
            JFrame parent = new JFrame();
            StringBuilder resultat = new StringBuilder();

            //pour choisir les resultat des fonction annee et mois
            try (MockedStatic<SystemeComptes> mocked =
                         mockStatic(SystemeComptes.class, CALLS_REAL_METHODS)) {


                mocked.when(() -> SystemeComptes.moisGUI(parent)).thenReturn(5);
                mocked.when(() -> SystemeComptes.anneeGUI(parent, 5)).thenReturn(2025);

                //par rapport aux requetes qu'on fait dans la vraie fonction
                when(co.prepareStatement(startsWith("select count(*) from Reservation where statut = 1"))).thenReturn(st);
                when(co.prepareStatement(startsWith("select count(*) from Reservation where MONTH"))).thenReturn(st2);
                when(st.executeQuery()).thenReturn(rs);
                when(st2.executeQuery()).thenReturn(rs2);
                when(rs.next()).thenReturn(true);
                when(rs2.next()).thenReturn(true);

                //3 reservations payees et 10 reseravtions au total sur ce mois la
                when(rs.getInt(1)).thenReturn(3);
                when(rs2.getInt(1)).thenReturn(10);


                StringBuilder res = SystemeComptes.reservations_payees(resultat, parent, co);


                assertNotNull(res);
                String texte = res.toString();

                assertTrue(texte.contains("Pendant le mois 5/2025"));
                assertTrue(texte.contains("3 réservations sont définitives"));
                assertTrue(texte.contains("10 réservations au total"));

                //on verifie qu'on a bien passe les bons parametres dans la requete
                verify(st).setInt(1, 5);
                verify(st).setInt(2, 2025);
                verify(st2).setInt(1, 5);
                verify(st2).setInt(2, 2025);
            }
        }catch (HeadlessException e){
            //pour dire "c'est pas grave, tu peux rien afficher et c'est ok"

        }


    }

    @Test
    void resa_pas_payees_en_cours() throws SQLException{

        StringBuilder resultat = new StringBuilder();

        //fonctionnalites de mockito
        when(co.prepareStatement(anyString())).thenReturn(st);
        when(st.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);

        //10 reservations non payes actuellement
        when(rs.getInt(1)).thenReturn(10);

        StringBuilder res = SystemeComptes.resa_pas_payees_en_cours(resultat, co);

        assertNotNull(res);
        String texte = res.toString();

        assertTrue(texte.contains("Réservations non payées en cours:"));
        assertTrue(texte.contains("il y a 10 réservations qui ne sont pas payées."));



    }

    @Test
    void depense_moyenne() throws SQLException{

        try{
            //on teste le cas ou on a choisi un mois et une annee


            //juste pour donner en parametre de la fonction qu'on teste
            JFrame parent = new JFrame();
            StringBuilder resultat = new StringBuilder();

            //pour choisir les resultat des fonction annee et mois
            try (MockedStatic<SystemeComptes> mocked = mockStatic(SystemeComptes.class, CALLS_REAL_METHODS)) {

                //on suppose quon a choisi le mois 5 et lannee 2025
                mocked.when(() -> SystemeComptes.moisGUI(parent)).thenReturn(5);
                mocked.when(() -> SystemeComptes.anneeGUI(parent, 5)).thenReturn(2025);


                when(co.prepareStatement(anyString())).thenReturn(st);
                when(st.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true);


                //en moyenne on paye 3.5€
                when(rs.getFloat(1)).thenReturn((float)3.5);



                StringBuilder res = SystemeComptes.reservations_payees(resultat, parent, co);


                assertNotNull(res);
                String texte = res.toString();

                assertTrue(texte.contains("Pendant le mois 5/2025"));
                assertTrue(texte.contains("La moyenne dépensée par un client est: 3.5"));

                //on verifie qu'on a bien passe les bons parametres dans la requete
                verify(st).setInt(1, 5);
                verify(st).setInt(2, 2025);

            }
        }catch (HeadlessException e){
            //pour dire "c'est pas grave, tu peux rien afficher et c'est ok"

        }

    }

    @Test
    void nombre_circuit_client() throws SQLException {

        try{
            //on teste le cas ou on a choisi un mois et une annee


            //juste pour donner en parametre de la fonction qu'on teste
            JFrame parent = new JFrame();
            StringBuilder resultat = new StringBuilder();

            //pour choisir les resultat des fonction annee et mois
            try (MockedStatic<SystemeComptes> mocked = mockStatic(SystemeComptes.class, CALLS_REAL_METHODS)) {

                //on suppose quon a choisi le mois 5 et lannee 2025
                mocked.when(() -> SystemeComptes.moisGUI(parent)).thenReturn(5);
                mocked.when(() -> SystemeComptes.anneeGUI(parent, 5)).thenReturn(2025);


                when(co.prepareStatement(anyString())).thenReturn(st);
                when(st.executeQuery()).thenReturn(rs);
                when(rs.next()).thenReturn(true);


                //en moyenne on commande 3.5 circuit par personne
                when(rs.getFloat(1)).thenReturn((float)3.5);



                StringBuilder res = SystemeComptes.reservations_payees(resultat, parent, co);


                assertNotNull(res);
                String texte = res.toString();

                assertTrue(texte.contains("Répartition des ventes en 5/2025"));
                assertTrue(texte.contains("En moyenne, une personne commande 3.5 circuits"));

                //on verifie qu'on a bien passe les bons parametres dans la requete
                verify(st).setInt(1, 5);
                verify(st).setInt(2, 2025);

            }
        }catch (HeadlessException e){
            //pour dire "c'est pas grave, tu peux rien afficher et c'est ok"

        }

    }

    @Test
    void repartition_vente_un_mois() throws SQLException {

        try{

            //juste pour donner en parametre de la fonction qu'on teste
            JFrame parent = new JFrame();
            StringBuilder resultat = new StringBuilder();

            when(co.prepareStatement(anyString())).thenReturn(st);
            when(st.executeQuery()).thenReturn(rs);
            //une seule ligne retournee, en mode ya que 1 seule reservation
            when(rs.next()).thenReturn(true, false);

            //la reservation a ete faite le 01/05/2025 sur le circuit 1
            when(rs.getDate("date_reservation")).thenReturn(Date.valueOf("2025-05-01"));
            when(rs.getInt("id_circuit")).thenReturn(1);



            try (MockedStatic<SystemeComptes> mocked = mockStatic(SystemeComptes.class, CALLS_REAL_METHODS)) {

                //on suppose quon a choisi le mois 5 et lannee 2025
                mocked.when(() -> SystemeComptes.moisGUI(parent)).thenReturn(5);
                mocked.when(() -> SystemeComptes.anneeGUI(parent, 5)).thenReturn(2025);


                StringBuilder res = SystemeComptes.repartition_vente_un_mois(resultat, parent, co);


                assertNotNull(res);
                String texte = res.toString();

                assertTrue(texte.contains("Répartition des ventes en 5/2025"));
                assertTrue(texte.contains("2025-05-01"));
                assertTrue(texte.contains("circuit numéro 1"));

            }
        }catch (HeadlessException e){
            //pour dire "c'est pas grave, tu peux rien afficher et c'est ok"

        }

    }
}