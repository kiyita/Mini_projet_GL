package gestionnaire;

import model.Agent;
import model.Client;
import model.Main;
import model.Personne;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Scanner;

public class GestionReservations {

    //CONSTRUCTEUR
    public GestionReservations() {
    }

    //METHODES



    public static void procedure_reservation(Personne p, int id_circuit) {
        //méthode pour gérer la procédure de réservation avec le paiement


        if (p instanceof Client) {//si on est un agent, on ne peut pas reserver de circuit
            Client c = (Client) p;

            try {
                Connection conn = GestionBDD.getConnection();

                //on recupere le nombre de places associees au circuit
                String requete1 = "select nb_place from Circuit where id_circuit=?;";
                PreparedStatement ps1 = conn.prepareStatement(requete1);
                ps1.setInt(1, id_circuit);
                ResultSet rs1 = ps1.executeQuery();
                rs1.next();
                int nb_places_circuit = rs1.getInt(1);

                //on recupere le nombre de places deja prises pour le circuit
                String requete2 = "select sum(nb_places_reservees) from Circuit join reservation on circuit.id_circuit = reservation.circuit where id_circuit=?;";
                PreparedStatement ps2 = conn.prepareStatement(requete2);
                ps2.setInt(1, id_circuit);
                ResultSet rs2 = ps2.executeQuery();
                rs2.next();
                int nb_places_prises = rs2.getInt(1);

                //on regarde combien il reste de places dispo
                int nb_places_restantes = nb_places_circuit - nb_places_prises;

                if(nb_places_restantes!=0){

                    //choix du nombre de places voulues
                    System.out.println("Combien de places voulez vous reserver pour ce circuit ? Il reste " + nb_places_restantes + " places.");
                    Scanner scanner = new Scanner(System.in);
                    int choix = -1;
                    while (choix < 1 || choix > nb_places_restantes) {
                        System.out.print("Votre choix: ");
                        if (scanner.hasNextInt()) {
                            choix = scanner.nextInt();
                            if (choix < 1 || choix > nb_places_restantes) {
                                System.out.println("Choix invalide. Veuillez entrer un nombre entre 1 et " + nb_places_restantes);
                            }
                        } else {
                            scanner.nextLine();
                            System.out.println("Entrée invalide. Veuillez entrer un nombre.");
                        }
                    }

                    //on regarde combien de circuits la personne a reserve et entierement paye pour appliquer une reduction
                    String requete4 = "select count(circuit) from reservation where client = ? and statut=1;";
                    PreparedStatement ps4 = conn.prepareStatement(requete4);
                    ps4.setString(1, c.getId_client());
                    ResultSet rs4 = ps4.executeQuery();
                    rs4.next();
                    int nb_circuits_reserves = rs4.getInt(1);


                    //procedure de paiement
                    //combien le circuit coute pour une personne
                    String requete3 = "select prix_personne from Circuit where id_circuit=?;";
                    PreparedStatement ps3 = conn.prepareStatement(requete3);
                    ps3.setInt(1, id_circuit);
                    ResultSet rs3 = ps3.executeQuery();
                    rs3.next();
                    int prix_personne = rs3.getInt(1);

                    //combien ca coute pour le nombre de places prises
                    float prix_total = prix_personne * choix;



                    System.out.println("Nous allons passer à la procédure de paiement : ");

                    if((nb_circuits_reserves+1)%3  == 0 ){
                        float prix_total2= prix_total - ( 5 *prix_total / 100);//remise de 5% tous les 3 voyages
                        System.out.println("\n %%% Félicitations %%% \n" +
                                ", comme vous avez déjà commandé un multiple de 3 circuits chez nous, " +
                                "vous avez le droit à une remise de 5% !");
                        System.out.println("1 place de ce circuit coute normalement : "+prix_personne+" euros par personne.\n " +
                                "Donc au total, vous devrez payer "+ prix_total+" euros. \n" +
                                "Mais avec la réduction, vous passez à "+prix_total2+" euros !");
                        prix_total=prix_total2;
                    }
                    else{
                        System.out.println("1 place de ce circuit coute : "+prix_personne+" euros par personne.\n " +
                                "Donc au total, vous devrez payer "+ prix_total+" euros. \n");
                    }

                    float acompte=prix_total* (float)0.1;
                    float reste_a_payer = prix_total-acompte;

                    System.out.println("un acompte de 10% est à payer maintenant, c'est à dire "+ acompte+" euros. \n" +
                            "(sans quoi la réservation ne sera pas comptabilisée)\n" +
                            "Vous devrez régler le reste maximum 1 mois avant le début du circuit.\n" +
                            "/!\\ Si vous ne payez pas les 90% restant 1 mois avant le début du circuit,\n" +
                            " la réservation sera annulée et vous ne pourrez pas être remboursé /!\\ \n" );


                    //paiement

                    System.out.println("Tapez oui pour valider le paiement ");


                    Scanner scanner2 = new Scanner(System.in);
                    String validation = "Zehahahahahaha";
                    while (!validation.equals("Y") && !validation.equals("y") && !validation.equals("O") && !validation.equals("oui") ) {
                        System.out.print("Votre choix: ");
                        if (scanner2.hasNextLine()) {
                            validation = scanner2.nextLine();
                            if (!validation.equals("Y") && !validation.equals("y") && !validation.equals("O") && !validation.equals("oui")) {
                                System.out.println("Choix invalide. Vous êtes obligé de dire oui :) ");
                            }
                        }
                    }

                    System.out.println("\n Acompte correctement paye \n");



                    LocalDate aujourdhui1 = LocalDate.now();
                    Date aujourdhui2 = Date.valueOf(aujourdhui1);

                    String inserer = "INSERT INTO reservation (statut, circuit, client, nb_places_reservees,date_reservation,montant_restant) VALUES (?,?,?,?,?,?);";
                    PreparedStatement ps5 = conn.prepareStatement(inserer);
                    ps5.setInt(2, id_circuit);
                    ps5.setString(3, c.getId_client());
                    ps5.setInt(4, choix);
                    ps5.setDate(5,aujourdhui2);



                    System.out.println("Voulez-vous payer le reste dès maintenant ?");


                    Scanner scanner3 = new Scanner(System.in);
                    String payer_plus = "Zehahahahahaha";
                    while (!payer_plus.equals("Y") && !payer_plus.equals("y") && !payer_plus.equals("O") && !payer_plus.equals("oui") && !payer_plus.equals("n") && !payer_plus.equals("N") && !payer_plus.equals("non")) {
                        System.out.print("Votre choix: ");
                        if (scanner3.hasNextLine()) {
                            payer_plus = scanner3.nextLine();
                            if (!payer_plus.equals("Y") && !payer_plus.equals("y") && !payer_plus.equals("O") && !payer_plus.equals("oui") && !payer_plus.equals("n") && !payer_plus.equals("N") && !payer_plus.equals("non")) {
                                System.out.println("Choix invalide. Vous devez répondre par Y ou N ");
                            }
                        }
                    }





                    if(payer_plus.equals("n") || payer_plus.equals("N") || payer_plus.equals("non")){

                        ps5.setInt(1, 0);//statut pas paye pour l'instant
                        ps5.setFloat(6,reste_a_payer);

                    }
                    else{
                        ps5.setInt(1, 1);//statut paye tout paye
                        ps5.setFloat(6,0);
                    }


                    ps5.executeUpdate();
                    System.out.println("Réservation bien enregistrée ! ");


                }
                else{//s'il ne reste plus aucune place disponible
                    System.out.println("Il n'y a plus de places restantes pour ce circuit. Vous ne pouvez donc pas le réserver");
                }


            } catch (SQLException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        else{
            Agent a = (Agent) p;
            System.out.println("Vous êtes un agent, connectez vous en tant que client si vous voulez réserver un circuit" +
                    "Votre id client est votre id agent ("+a.getId_agent()+") avec un c à la place du a au début");
            Main.main(null);
            }
    }

    public static void paiement_restant(int id_reservation) {
        //méthode pour gérer le paiement du reste du montant
        try{
            Connection co = GestionBDD.getConnection();

            String requete1 = "select montant_restant, date_depart from reservation join circuit on circuit.id_circuit = reservation.circuit where id_reservation=?;";
            PreparedStatement ps1 = co.prepareStatement(requete1);
            ps1.setInt(1, id_reservation);
            ResultSet rs1 = ps1.executeQuery();
            rs1.next();
            float reste_a_payer = rs1.getFloat(1);
            Date date_depart = rs1.getDate(2);
            LocalDate date_depart2= date_depart.toLocalDate();
            long temps_restant = ChronoUnit.DAYS.between(LocalDate.now(), date_depart2.minusMonths(1));


            System.out.println("Il reste "+reste_a_payer+" euros a payer.\n" +
                    "Vous pouvez soit tout payer maintenant, soit ne rien faire.\n" +
                    "Il vous reste " + temps_restant + " jours pour payer ce qui reste avant que votre réservation ne soit annulée.");



            System.out.println("Voulez-vous payer le reste dès maintenant ?");


            Scanner scanner3 = new Scanner(System.in);
            String payer_plus = "Zehahahahahaha";
            while (!payer_plus.equals("Y") && !payer_plus.equals("y") && !payer_plus.equals("O") && !payer_plus.equals("oui") && !payer_plus.equals("n") && !payer_plus.equals("N") && !payer_plus.equals("non")) {
                System.out.print("Votre choix: ");
                if (scanner3.hasNextLine()) {
                    payer_plus = scanner3.nextLine();
                    if (!payer_plus.equals("Y") && !payer_plus.equals("y") && !payer_plus.equals("O") && !payer_plus.equals("oui") && !payer_plus.equals("n") && !payer_plus.equals("N") && !payer_plus.equals("non")) {
                        System.out.println("Choix invalide. Vous devez répondre par Y ou N ");
                    }
                }
            }


            if(payer_plus.equals("n") || payer_plus.equals("N") || payer_plus.equals("non")){
                Main.main(null);

            }
            else{
                String requete2 = "UPDATE reservation SET montant_restant = 0, statut = 1 WHERE id_reservation=?;";
                PreparedStatement ps2 = co.prepareStatement(requete2);
                ps2.setInt(1, id_reservation);

                ps2.executeUpdate();
                System.out.println("Le paiement restant a bien été effectué !");

                Main.main(null);
            }




        } catch (SQLException e) {
            System.out.println("Erreur : "+e.getMessage());
        }

    }


    public static void verifier_paiement_acomptes(String id_client) {
        //méthode pour vérifier les paiements des acomptes
        //pour envoyer une notif pour dire 'il faut que tu finisses de payer ces reservations'

        try {
            Connection conn = GestionBDD.getConnection();

            String requete = "select id_reservation from Reservation where client = ? and statut=0;";
            PreparedStatement ps = conn.prepareStatement(requete);
            ps.setString(1, id_client);
            ResultSet rs = ps.executeQuery();


            while (rs.next()) {
                int id = rs.getInt("id_reservation");


                String requete2 = "select date_depart,montant_restant from Reservation join circuit on circuit.id_circuit= reservation.circuit where id_reservation=?;";
                PreparedStatement ps2 = conn.prepareStatement(requete2);
                ps2.setInt(1, id);
                ResultSet rs2 = ps2.executeQuery();
                if(rs2.next()){
                    LocalDate temps_restant = ((rs2.getDate("date_depart")).toLocalDate()).minusMonths(1);
                    float reste_a_payer = rs2.getFloat("montant_restant");

                    System.out.print("\n/!\\Votre réservation numéro "+id+" n'est pas encore payée complètement. \n" +
                            "Vous avez jusqu'au "+ temps_restant+" pour payer les "+reste_a_payer+" euros restants.\n" +
                            "Pour payer le montant restant, allez dans 'voir mes reservations'. \n");

                }



            }
        }
        catch(SQLException e){
            System.out.println("Erreur SQL : "+e.getMessage());
        }

    }


    public static void supprimer_reservation_impayee(String id_client) {
        //méthode pour supprimer les réservations impayées
        // a appeler quand un client se connecte pour dire : "he ta reservation bidule a ete supprimee"
        try{
            Connection co = GestionBDD.getConnection();

            String requete1 = "select id_reservation from reservation join circuit on circuit.id_circuit=reservation.circuit where statut=0 and TIMESTAMPDIFF(MONTH, now(), date_depart)<1 and client = ?;" ;
            PreparedStatement ps1 = co.prepareStatement(requete1);
            ps1.setString(1, id_client);
            ResultSet rs1 = ps1.executeQuery();

            while (rs1.next()) {
                int id = rs1.getInt("id_reservation");

                System.out.print("\n/!\\Votre réservation numéro "+id);

                String requete2 = "delete from reservation where id_reservation=?;";
                PreparedStatement ps2 = co.prepareStatement(requete2);
                ps2.setInt(1, id);
                ps2.executeUpdate();
                System.out.println(" a été supprimée car vous n'avez pas payé dans le temps imparti.\n");

            }

        }
        catch (SQLException e){
            System.out.println("erreur sql : "+ e.getMessage());
        }

    }


    public static void supprimer_reservation_impayee() {
        //méthode pour supprimer toutes les réservations impayées
        //a appeler si on vuet faire un gros nettoyage mais le client ne sera pa s prevenu que sa reservation a ete sup
        try{
            Connection co = GestionBDD.getConnection();

            String requete1 = "select id_reservation from reservation join circuit on circuit.id_circuit=reservation.circuit where statut=0 and TIMESTAMPDIFF(MONTH, now(), date_depart)<1;" ;
            PreparedStatement ps1 = co.prepareStatement(requete1);
            ResultSet rs1 = ps1.executeQuery();

            while (rs1.next()) {
                int id = rs1.getInt("id_reservation");

                System.out.print("Suppression de la réservation numéro "+id);

                String requete2 = "delete from reservation where id_reservation=?;";
                PreparedStatement ps2 = co.prepareStatement(requete2);
                ps2.setInt(1, id);
                ps2.executeUpdate();
                System.out.println(" confirmée");

            }

        }
        catch (SQLException e){
            System.out.println("erreur sql : "+ e.getMessage());
        }

    }


}
