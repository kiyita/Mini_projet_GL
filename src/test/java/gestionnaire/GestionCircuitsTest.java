package gestionnaire;


import model.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.OngoingStubbing;


import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GestionCircuitsTest {
    @Mock
    Connection co;

    @Mock
    PreparedStatement st;

    @Mock
    PreparedStatement st2;

    @Mock
    PreparedStatement st3;

    @Mock
    PreparedStatement st4;

    @Mock
    ResultSet rs;

    @Mock
    ResultSet rs2;

    @Test
    void filtrage_circuits() throws SQLException{

        //le select sur les circuit
        when(co.prepareStatement(startsWith("SELECT DISTINCT"))).thenReturn(st);
        //le select sur les depalcements jouraliers
        when(co.prepareStatement(startsWith("SELECT * FROM deplacementjournalier"))).thenReturn(st2);

        when(st.executeQuery()).thenReturn(rs);
        when(st2.executeQuery()).thenReturn(rs2);

        //ce qu'on veut obtenir de la requete de circuit
        //1 seule ligne, odnc un suel circuit qui existe d'apres les criteres donnes
        when(rs.next()).thenReturn(true, false);


        //on fait paris-lyon entre le 1e et le 1 decembre 2025, ya 20 places dispo, ca coute 100 sous et l'id c'est 1
        when(rs.getInt("id_circuit")).thenReturn(1);
        when(rs.getString("ville_depart_nom")).thenReturn("Paris");
        when(rs.getString("ville_arrivee_nom")).thenReturn("Lyon");
        when(rs.getString("pays_depart")).thenReturn("France");
        when(rs.getString("pays_arrivee")).thenReturn("France");
        when(rs.getInt("nb_place")).thenReturn(20);
        when(rs.getTimestamp("date_depart"))
                .thenReturn(Timestamp.valueOf(LocalDateTime.of(2025, 12, 1, 10, 0)));
        when(rs.getTimestamp("date_arrivee"))
                .thenReturn(Timestamp.valueOf(LocalDateTime.of(2025, 12, 2, 18, 0)));
        when(rs.getInt("prix_personne")).thenReturn(100);




        //pour les depalcements journaleirs, yen a que 1 qi fait paris lyon ducoup
        when(rs2.next()).thenReturn(true, false);

        when(rs2.getInt("num_journee")).thenReturn(1);
        when(rs2.getString("ville_depart")).thenReturn("Paris");
        when(rs2.getString("ville_arrivee")).thenReturn("Lyon");
        when(rs2.getTimestamp("heure_depart")).thenReturn(Timestamp.valueOf(LocalDateTime.of(2025, 12, 1, 10, 0)));
        when(rs2.getTimestamp("heure_arrivee")).thenReturn(Timestamp.valueOf(LocalDateTime.of(2025, 12, 2, 18, 0)));

        //on fait l'appel a la fonction dans le cas ou la personne n'a demande aucun parametre precis
        ArrayList<Circuit> circuit = GestionCircuits.filtrage_circuitsGUI("", "", "", "", "", "", 1, co, null);


        assertNotNull(circuit);
        assertEquals(1, circuit.size());

        Circuit c = circuit.getFirst();
        assertEquals(1, c.getId_circuit());
        assertEquals(20, c.getNb_place());
        //assertEquals("Paris", c.getVille_depart());
        assertEquals(1, c.getSuite_deplacements().size());
        assertEquals(100, c.getPrix_personne());

    }

    @Test
    void creation_circuitGUI() throws SQLException {

        //le 1e insert et on veut le generated key comme dans le code de base sinon panqiue
        when(co.prepareStatement(startsWith("INSERT INTO circuit"), eq(PreparedStatement.RETURN_GENERATED_KEYS))).thenReturn(st);
        //le 2e insert
        when(co.prepareStatement(startsWith("INSERT INTO deplacementjournalier"))).thenReturn(st2);

        when(st.getGeneratedKeys()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        //en gros la cle priamire generee par le code c'est 666
        when(rs.getInt(1)).thenReturn(666);


        ArrayList<DeplacementJournalier> deplacements = new ArrayList<>();

        //on va supposer qu'on fait Paris-Lyon-La Crau en 2 jours
        deplacements.add(new DeplacementJournalier(
                1,
                1,
                LocalDateTime.of(2025, 12, 1, 10, 0),
                LocalDateTime.of(2025, 12, 1, 18, 0),
                new Ville("Paris"),
                new Ville("Lyon")));

        deplacements.add(new DeplacementJournalier(
                2,
                2,
                LocalDateTime.of(2025, 12, 2, 9, 0),
                LocalDateTime.of(2025, 12, 2, 13, 0),
                new Ville("Lyon"),
                new Ville("La Crau")));

        //on cree un circuit avce les 2 jours de deplacements du dessus et le prix c'est 666 sous et ya 20 places
        boolean result = GestionCircuits.creation_circuitGUI(20, 666, deplacements, co, null);


        assertTrue(result);

        //est ce que ca c'est bien execute comme on voudrait pour le circuit
        verify(st).executeUpdate();
        verify(st).getGeneratedKeys();

        //et les 2 insert de depalcement journaliers aussi
        verify(st2, times(2)).executeUpdate();

    }


    @Test
    void suppression_circuitGUI() throws SQLException{
        //en supposant que la suppression marcher

        when(co.prepareStatement(startsWith("DELETE FROM deplacementjournalier"))).thenReturn(st);
        when(co.prepareStatement(startsWith("DELETE FROM circuit"))).thenReturn(st2);

        //on surppime 1 ligne e tca marche
        when(st2.executeUpdate()).thenReturn(1);

        //on surrpime le circuit d'id 666
        boolean result = GestionCircuits.suppression_circuitGUI(666, co, null);

        assertTrue(result);

        //on verifie qu'on a bien donne les bons param et que ca c'est execute
        //d'abord les depalcemebts hournaliers
        verify(st).setInt(1, 666);
        verify(st).executeUpdate();
        //puis le circuit
        verify(st2).setInt(1, 666);
        verify(st2).executeUpdate();



        //et dans le cas ou la suppresionn a pas marche, genre si le circuit 999 existe pas par exemple
        when(co.prepareStatement(anyString())).thenReturn(st, st2);

        //pour dire ca a pas amrche
        when(st2.executeUpdate()).thenReturn(0);

        boolean result2 = GestionCircuits.suppression_circuitGUI(999, co, null);

        assertFalse(result2);

    }

    @Test
    void modification_circuitGUI() throws SQLException{
        //1 seul depalcement jiuranlier dans le circuit donc on arrive dans les 2 if de la methode de base
        //a savoir le dep qu'on modif c'est a la fois le 1e et le dernier dep du circuit

        //st pour le 1e update qu'on fait
        when(co.prepareStatement(startsWith("UPDATE deplacementjournalier"))).thenReturn(st);
        //st2 pour le select pour voir si c'est 1e journee ou denriere journee
        when(co.prepareStatement(startsWith("SELECT MAX"))).thenReturn(st2);
        //st3 pour le 2e update de ville depart
        when(co.prepareStatement(startsWith("UPDATE circuit SET ville_depart"))).thenReturn(st3);
        //st4 pour le 3e update de ville arrivee
        when(co.prepareStatement(startsWith("UPDATE circuit SET ville_arrivee"))).thenReturn(st4);

        //on veut que la modif marche
        when(st.executeUpdate()).thenReturn(1);

        when(st2.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getInt("nb_journees")).thenReturn(1);

        //le jour qu'on veut mettre a la place de ce qu'on avait avant
        DeplacementJournalier nouveau = new DeplacementJournalier(1, 1,
                LocalDateTime.of(2025, 12, 1, 10, 0),
                LocalDateTime.of(2025, 12, 1, 18, 0),
                new Ville("Paris"), new Ville("Lyon"));

        //on modifie la 1e journee du circuit 666
        boolean result = GestionCircuits.modification_circuitGUI(666, 1, nouveau, co, null);

        //ca amarche comme on veut
        assertTrue(result);

        //on a bien effectue le 1e update
        verify(st).executeUpdate();
        //on a bie neffectue le sleect
        verify(st2).executeQuery();
        //on a bie nfait les 2 update de ville_depart et ville_arrivee
        verify(st3).executeUpdate();
        verify(st4).executeUpdate();

    }

    @Test
    void creation_villeGUI() throws SQLException {

        when(co.prepareStatement(startsWith("INSERT INTO hotel"), eq(PreparedStatement.RETURN_GENERATED_KEYS))).thenReturn(st);
        when(co.prepareStatement(startsWith("INSERT INTO ville"))).thenReturn(st2);

        when(st.executeUpdate()).thenReturn(1);
        when(st2.executeUpdate()).thenReturn(1);



        Ville result = GestionCircuits.creation_villeGUI("Petaouchnok les Pins", "France", "oui", 20, co, null);


        assertNotNull(result);
        assertEquals("Petaouchnok les Pins", result.getNom());
        assertEquals("France", result.getPays());

        assertNotNull(result.getHotel());
        assertEquals("oui", result.getHotel().getNomHotel());
        assertEquals(20, result.getHotel().getNb_etoiles());

        //les param du insert de l'hotel
        verify(st).setString(1, "Petaouchnok les Pins");
        verify(st).setString(2, "oui");
        verify(st).setInt(3, 20);
        verify(st).executeUpdate();

        //les param du insert de la ville
        verify(st2).setString(1, "Petaouchnok les Pins");
        verify(st2).setString(2, "France");
        verify(st2).setString(3, "Petaouchnok les Pins");
        verify(st2).executeUpdate();

    }

    @Test
    void verifierEtChargerVilleGUI() throws SQLException{

        when(co.prepareStatement(anyString())).thenReturn(st);
        when(st.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);

        when(rs.getString("pays")).thenReturn("Fronce");
        when(rs.getString("hotel_nom_ville")).thenReturn("hotelu");

        Ville ville = GestionCircuits.verifierEtChargerVilleGUI("villlle",co, null);

        assertNotNull(ville);
        verify(st).setString(1, "villlle");
        verify(st).executeQuery();

    }

    @Test
    void obtenirTousLesCircuitsGUI() throws SQLException {
        when(co.prepareStatement(anyString())).thenReturn(st);
        when(st.executeQuery()).thenReturn(rs);

        //si on veyt 2 lignes de resultat, genre ya 2 circuits
        when(rs.next()).thenReturn(true, true, false);

        when(rs.getInt("id_circuit")).thenReturn(1, 2);
        when(rs.getString("ville_depart")).thenReturn("Villeurbagne", "La Crahu");
        when(rs.getString("ville_arrivee")).thenReturn("Lyon", "Toulon");

        LocalDateTime date1 = LocalDateTime.of(2025, 12, 1, 8, 0);
        LocalDateTime date2 = LocalDateTime.of(2026, 12, 2, 9, 30);

        when(rs.getTimestamp("date_depart")).thenReturn(Timestamp.valueOf(date1), Timestamp.valueOf(date2));
        when(rs.getInt("prix_personne")).thenReturn(10, 5);


        ArrayList<Circuit> result = GestionCircuits.obtenirTousLesCircuitsGUI(co);

        assertNotNull(result);
        assertEquals(2, result.size());

        Circuit c1 = result.get(0);
        assertEquals(1, c1.getId_circuit());
        assertEquals("Villeurbagne", c1.getVille_depart().getNom());
        assertEquals("Lyon", c1.getVille_arrivee().getNom());
        assertEquals(10, c1.getPrix_personne());
        assertEquals(date1, c1.getDate_depart());

        Circuit c2 = result.get(1);
        assertEquals(2, c2.getId_circuit());
        assertEquals("La Crahu", c2.getVille_depart().getNom());
        assertEquals("Toulon", c2.getVille_arrivee().getNom());
        assertEquals(5, c2.getPrix_personne());
        assertEquals(date2, c2.getDate_depart());


        verify(st).executeQuery();
        verify(rs, times(3)).next();

    }

    @Test
    void obtenirJourneesCircuitGUI() throws SQLException{


        when(co.prepareStatement(anyString())).thenReturn(st);
        when(st.executeQuery()).thenReturn(rs);

        //imaginons qu'on a 2 jorunees
        when(rs.next()).thenReturn(true, true, false);
        when(rs.getInt("num_journee")).thenReturn(1, 2);


        ArrayList<Integer> result = GestionCircuits.obtenirJourneesCircuitGUI(666, co);


        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1, result.get(0));
        assertEquals(2, result.get(1));


        verify(st).setInt(1, 666);
        verify(st).executeQuery();
        verify(rs, times(3)).next();
        verify(rs, times(2)).getInt("num_journee");


    }

    @Test
    void obtenirDateJourneeGUI() throws SQLException{

        LocalDate expectedDate = LocalDate.of(2025, 12, 1);

        when(co.prepareStatement(anyString())).thenReturn(st);
        when(st.executeQuery()).thenReturn(rs);

        when(rs.next()).thenReturn(true);
        when(rs.getDate("date_journee")).thenReturn(Date.valueOf(expectedDate));


        LocalDate resultat = GestionCircuits.obtenirDateJourneeGUI(666, 1, co, null);


        assertNotNull(resultat);
        assertEquals(expectedDate, resultat);


        verify(st).setInt(1, 666);
        verify(st).setInt(2, 1);
        verify(st).executeQuery();
        verify(rs).next();
        verify(rs).getDate("date_journee");

    }
}