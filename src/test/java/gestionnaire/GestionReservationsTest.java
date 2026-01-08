package gestionnaire;

import model.Client;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;


import javax.swing.*;
import java.sql.*;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;



@ExtendWith(MockitoExtension.class)
class GestionReservationsTest {

    @Mock
    Connection co;

    @Mock
    PreparedStatement ps1;
    @Mock
    PreparedStatement ps2;
    @Mock
    PreparedStatement ps3;
    @Mock
    PreparedStatement ps4;
    @Mock
    PreparedStatement ps5;
    @Mock
    PreparedStatement ps6;

    @Mock
    CallableStatement cs;

    @Mock
    ResultSet rs;
    @Mock
    ResultSet rs2;
    @Mock
    ResultSet rs3;
    @Mock
    ResultSet rs4;


    //pour ne pas voir apparaitre des bouts de l'interface graphique
    @BeforeAll
    static void headless() {
        System.setProperty("java.awt.headless", "true");
    }



    @Test
    void procedure_reservationGUI() throws SQLException {
        //On a un client qui veut 1 place, sachant qu'il reste des places sur le circuit,
        // et il paye l'acompte mais pas le reste et tout marche bieng


        //try{


            Client client = new Client("c1", "Escobato sur l'eau", "Pablo", "quelque part", 666, "oui");

            //pour dire que je vais mock les methodes staiques de Swing
            try (MockedStatic<JOptionPane> mockPane = mockStatic(JOptionPane.class)) {


                //oui c'est 1, 4 puis 3 pour coller avec ce que j'ai fait
                // dans la fonction d'origine meme si c'est suspect
                //et ps6 c'est l'equivalent du psUpdate
                when(co.prepareStatement(anyString())).thenReturn(ps1, ps4, ps3, ps5, ps6);

                when(ps1.executeQuery()).thenReturn(rs);
                //when(ps2.executeQuery()).thenReturn(rs2);
                when(ps4.executeQuery()).thenReturn(rs4);
                when(ps3.executeQuery()).thenReturn(rs3);

                //nombre de place qui restent pour le circuit = 10
                when(rs.next()).thenReturn(true);
                when(rs.getInt(1)).thenReturn(10);

                /*
                //nombre de places qui ont deja ete prises = 5
                when(rs2.next()).thenReturn(true);
                when(rs2.getInt(1)).thenReturn(5);*/

                //le nombr ede circuit que le client a deja reserve et completment payes = 0
                when(rs4.next()).thenReturn(true);
                when(rs4.getInt(1)).thenReturn(0);

                //le prix par personne pour ce cirucit
                when(rs3.next()).thenReturn(true);
                when(rs3.getInt(1)).thenReturn(100);

                //on mock l'interface graphique pour dire tqt ca marche, j'ai ecrit que je voulais 1 place
                mockPane.when(() -> JOptionPane.showInputDialog(any(), anyString(), anyString())).thenReturn("1");

                //la c'est le moment ou tu dis 'oui je veux bien payer lacompte mais je veuc pas payer tout direct'
                mockPane.when(() -> JOptionPane.showConfirmDialog(any(), anyString(), anyString(), anyInt(), anyInt()))
                        .thenReturn(JOptionPane.YES_OPTION)
                        .thenReturn(JOptionPane.NO_OPTION);

                //pour faire taire le message qui te dit que c'est okayyyyy
                mockPane.when(() -> JOptionPane.showMessageDialog(any(), anyString(), anyString(), anyInt())).thenAnswer(inv -> null);

                //on reserve le circuit numero 1
                boolean resultat = GestionReservations.procedure_reservationGUI(client, 1, co);


                assertTrue(resultat);
                //le insert into reservation et la modif sur le nombre de places restantes
                verify(ps5).executeUpdate();
                verify(ps6).executeUpdate();
            }

        /*}catch (HeadlessException e){
            //se passe rien mais c'est normal qu'il n'y ai pas de fenetre swing en gros
        }*/



    }


    @Test
    void paiement_restantGUI() throws SQLException {
        //on suppose que la reservatgion existe bien et qu'il reste 100 sous a payer
        //et il reste 2 mois pour payer
        //l'id de reservation c'est 666

        Client client = new Client("c1", "Escobato sur l'eau", "Pablo", "quelque part", 666, "oui");

        when(co.prepareStatement(anyString())).thenReturn(ps1).thenReturn(ps2);

        when(ps1.executeQuery()).thenReturn(rs);

        when(rs.next()).thenReturn(true);
        //il reste 100 sous a payer
        when(rs.getFloat(1)).thenReturn(100f);
        //et il reste 2 mois pour payer donc tranquille
        when(rs.getDate(2)).thenReturn(Date.valueOf(LocalDate.now().plusMonths(2)));

        //on dit qu'on va mock les methodes statiques de Swing
        try (MockedStatic<JOptionPane> mockPane = mockStatic(JOptionPane.class)) {

            mockPane.when(() -> JOptionPane.showMessageDialog(any(), anyString(), anyString(), anyInt())).thenAnswer(inv -> null);

            //"oui je veux payer tout le reste maintenant" :
            mockPane.when(() -> JOptionPane.showConfirmDialog(any(), anyString(), anyString(), anyInt(), anyInt())).thenReturn(JOptionPane.YES_OPTION);


            boolean result = GestionReservations.paiement_restantGUI(666, client, co);

            //"ca a marche" :
            assertTrue(result);
            //on a bien fait le update yipee
            verify(ps1).setInt(1, 666);
            verify(ps2).setInt(1, 666);
            verify(ps2).executeUpdate();
        }


    }

    @Test
    void verifier_paiement_restantGUI() throws SQLException{


        when(co.prepareStatement(anyString())).thenReturn(ps1).thenReturn(ps2);

        when(ps1.executeQuery()).thenReturn(rs);
        when(ps2.executeQuery()).thenReturn(rs2);

        //ya une et une seule reservation qui n'est pas apyee et son id c'est 666
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("id_reservation")).thenReturn(666);

        //il me reste 2 mois pour payer les 666 sous restant
        when(rs2.next()).thenReturn(true);
        when(rs2.getDate("date_depart")).thenReturn(Date.valueOf(LocalDate.now().plusMonths(2)));
        when(rs2.getFloat("montant_restant")).thenReturn(666f);


        try (MockedStatic<JOptionPane> mockPane = mockStatic(JOptionPane.class)) {

            //si ya une itnerface qui veut s'afficher bah en fait non
            mockPane.when(() -> JOptionPane.showMessageDialog(any(), anyString(), anyString(), anyInt())).thenAnswer(inv -> null);


            //l'id du client c'est 1, je veux pas que ca renvoie d'erreur
            assertDoesNotThrow(() -> GestionReservations.verifier_paiement_restantGUI("c1", co));

            //pour verifier que en vrai ya un message qui est cense s'afficher quand meme
            mockPane.verify(() -> JOptionPane.showMessageDialog(
                            isNull(),
                            contains("réservation numéro 666"),
                            eq("Réservations impayées"),
                            eq(JOptionPane.WARNING_MESSAGE)
                    ));
        }


    }

    /*@Test
    void supprimer_reservation_impayeeGUI() throws SQLException {
        //un peu comme le test du dessus, on veut verifier que en back il se passe des choses meme si
        // en vrai ya rien qui est retourne

        when(co.prepareStatement(anyString())).thenReturn(ps1).thenReturn(ps2);
        when(ps1.executeQuery()).thenReturn(rs);

        //faut supprimer la reservation 666 qui n'a pas ete paye
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("id_reservation")).thenReturn(666);

        // je veux toujours pas voir de vrai interface swing dans mes tests
        try (MockedStatic<JOptionPane> mockPane = mockStatic(JOptionPane.class)) {

            //donc je fais taire l'affichage
            mockPane.when(() -> JOptionPane.showMessageDialog(any(), anyString(), anyString(), anyInt())).thenAnswer(inv -> null);

            //pour etre sur qu'il n'y ai pas d'exception relevee
            assertDoesNotThrow(() -> GestionReservations.supprimer_reservation_impayeeGUI("c1", co));

            //on verifie qu'on a bien appele le DELETE sur la reservation numero 666
            verify(ps2).setInt(1, 666);
            verify(ps2).executeUpdate();

            //on verifie que en vrai le client a bien recu une alerte pour dire que sa reservation a bien ete supprimee
            mockPane.verify(() -> JOptionPane.showMessageDialog(isNull(), contains("666 a été supprimée"),
                    eq("Réservations supprimées"), eq(JOptionPane.WARNING_MESSAGE)));
        }
    }*/





    @Test
    void testSupprimer_reservation_impayeeGUI() throws SQLException {

        when(co.prepareCall(anyString())).thenReturn(cs);
        when(cs.getResultSet()).thenReturn(rs);

        //faut supprimer la reservation 666 qui n'a pas ete paye
        when(rs.next()).thenReturn(true, false);
        when(rs.getInt("id_reservation")).thenReturn(666);

        // je veux toujours pas voir de vrai interface swing dans mes tests
        try (MockedStatic<JOptionPane> mockPane = mockStatic(JOptionPane.class)) {

            //donc je fais taire l'affichage
            mockPane.when(() -> JOptionPane.showMessageDialog(any(), anyString(), anyString(), anyInt())).thenAnswer(inv -> null);

            //pour etre sur qu'il n'y ai pas d'exception relevee
            assertDoesNotThrow(() -> GestionReservations.supprimer_reservation_impayeeGUI("c1", co));

            //on verifie qu'on a bien appele le DELETE sur la reservation numero 666
            verify(cs).setString(1, "c1");
            verify(cs).execute();

            //on verifie que en vrai le client a bien recu une alerte pour dire que sa reservation a bien ete supprimee
            mockPane.verify(() -> JOptionPane.showMessageDialog(isNull(), contains("666 a été supprimée"),
                    eq("Réservations supprimées"), eq(JOptionPane.WARNING_MESSAGE)));
        }

    }


    @Test
    void annuler_reservationGUI() throws SQLException{

        Client client = new Client("c1", "Escobato sur l'eau", "Pablo", "quelque part", 666, "oui");

        //on regarde les infos de la reservations, puis on la supprime et
        // on met a jour le nombre de places restantes pour le circuit
        when(co.prepareStatement(anyString())).thenReturn(ps1).thenReturn(ps2).thenReturn(ps3);

        // Résultat SELECT info réservation
        when(ps1.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);

        //on va dire qu'il faut encore payer 150 sous, qu'on a reserva 3 places sur le circuit 666
        // qui fait Villeurbagne La Crahu
        when(rs.getBoolean("statut")).thenReturn(false);
        when(rs.getFloat("montant_restant")).thenReturn(150f);
        when(rs.getInt("nb_places_reservees")).thenReturn(3);
        when(rs.getInt("circuit")).thenReturn(666);
        when(rs.getString("ville_depart")).thenReturn("Villeurbagne");
        when(rs.getString("ville_arrivee")).thenReturn("La Crahu");


        //pour pas afficher les trucs swing
        try (MockedStatic<JOptionPane> mockPane = mockStatic(JOptionPane.class)) {

            //"oui je veux annuler ma reservation"
            mockPane.when(() -> JOptionPane.showConfirmDialog(isNull(), anyString(), eq("Confirmation d'annulation"),
                    eq(JOptionPane.YES_NO_OPTION), eq(JOptionPane.WARNING_MESSAGE)))
                    .thenReturn(JOptionPane.YES_OPTION);

            //pas affiher
            mockPane.when(() -> JOptionPane.showMessageDialog(any(), anyString(), anyString(), anyInt())).thenAnswer(inv -> null);


            boolean resultat = GestionReservations.annuler_reservationGUI(666,client, co);


            assertTrue(resultat);

            //est ce qu'on a bien passe les bonnes valeurs en parametres et est ce que ca a bien eu lieu
            verify(ps2).setInt(1, 666);
            verify(ps2).executeUpdate();

            verify(ps3).setInt(1, 3);
            verify(ps3).setInt(2, 666);
            verify(ps3).executeUpdate();

            //est ce qu'un message pour confirmer l'annulation a bien eu lieu
            mockPane.verify(() -> JOptionPane.showMessageDialog(isNull(), contains("Réservation annulée"),
                    eq("Succès"), eq(JOptionPane.INFORMATION_MESSAGE)));
        }




    }
}