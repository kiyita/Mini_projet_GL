package gestionnaire;

import model.Agent;
import model.Client;
import model.Personne;

import javax.swing.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Classe permettant de gérer les réservations avec la création, l'annulation, la suppression des
 * réservations impayées ou encore le paiement du montant restant d'une réservation
 */
public class GestionReservations {



    //METHODES GUI

    /**
     * Permet de réserver un circuit et d'enregistrer la réservation. Demande à l'utilisateur le nombre
     * de places qu'il souhaite réserver et lui indique le prix à payer (réduction de 5% si un multiple
     * de 3 circuits ont déjà été réservés et complètement payés). L'utilisateur peut payer la somme totale
     * d'un coup ou payer d'abord l'acompte de 10% puis le reste plus tard
     * @param p client souhaitant réserver un circuit
     * @param id_circuit identifiant du circuit à réserver
     * @param conn connexion à la base de données
     * @return vrai si la réservation a bien été enregistrée dans la base de données, faux sinon
     */
    public static boolean procedure_reservationGUI(Personne p, int id_circuit, Connection conn) {
        //méthode GUI pour gérer la procédure de réservation
        //il me faut id_circuit, id client, nb de places reservees à demander
        //statut pas payé de base, date de réservation est aujourd'hui

        if (p instanceof Client) {
            Client c = (Client) p;

            try {

                //on recupere le nombre de places associees au circuit
                String requete1 = "select nb_place from Circuit where id_circuit=?;";
                PreparedStatement ps1 = conn.prepareStatement(requete1);
                ps1.setInt(1, id_circuit);
                ResultSet rs1 = ps1.executeQuery();
                rs1.next();
                int nb_places_restantes = rs1.getInt(1);

                /*
                en fait l'attribut nombre de place qui est dans la table circuit evolue au fil du temps,
                c'est pas le nombre de place qu'on a au debut
                //on recupere le nombre de places deja prises pour le circuit
                String requete2 = "select sum(nb_places_reservees) from Circuit join reservation on circuit.id_circuit = reservation.circuit where id_circuit=?;";
                PreparedStatement ps2 = conn.prepareStatement(requete2);
                ps2.setInt(1, id_circuit);
                ResultSet rs2 = ps2.executeQuery();
                rs2.next();
                int nb_places_prises = rs2.getInt(1);*/

                //on regarde combien il reste de places dispo
                //int nb_places_restantes = nb_places_circuit ;//- nb_places_prises;

                if (nb_places_restantes != 0) {
                    //choix du nombre de places voulues
                    String messageNbPlaces = "Combien de places voulez vous reserver pour ce circuit ? Il reste " + nb_places_restantes + " places.";
                    
                    String inputNbPlaces = JOptionPane.showInputDialog(null, messageNbPlaces, "1");
                    if (inputNbPlaces == null) {
                        return false; // Annulation
                    }

                    int choix = -1;
                    try {
                        choix = Integer.parseInt(inputNbPlaces);
                        while (choix < 1 || choix > nb_places_restantes) {
                            JOptionPane.showMessageDialog(null, "Choix invalide. Veuillez entrer un nombre entre 1 et " + nb_places_restantes, "Erreur", JOptionPane.ERROR_MESSAGE);
                            inputNbPlaces = JOptionPane.showInputDialog(null, messageNbPlaces, "1");
                            if (inputNbPlaces == null) {
                                return false; // Annulation
                            }
                            choix = Integer.parseInt(inputNbPlaces);
                        }
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(null, "Entrée invalide. Veuillez entrer un nombre.", "Erreur", JOptionPane.ERROR_MESSAGE);
                        return false;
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

                    StringBuilder messagePaiement = new StringBuilder();
                    messagePaiement.append("Nous allons passer à la procédure de paiement :\n\n");

                    if ((nb_circuits_reserves + 1) % 3 == 0) {
                        float prix_total2 = prix_total - (5 * prix_total / 100); //remise de 5% tous les 3 voyages
                        messagePaiement.append("\n %%% Félicitations %%% \n");
                        messagePaiement.append("comme vous avez déjà commandé un multiple de 3 circuits chez nous, ");
                        messagePaiement.append("vous avez le droit à une remise de 5% !\n\n");
                        messagePaiement.append("1 place de ce circuit coute normalement : ").append(prix_personne).append(" euros par personne.\n");
                        messagePaiement.append("Donc au total, vous devrez payer ").append(prix_total).append(" euros. \n");
                        messagePaiement.append("Mais avec la réduction, vous passez à ").append(prix_total2).append(" euros !");
                        prix_total = prix_total2;
                    } else {
                        messagePaiement.append("1 place de ce circuit coute : ").append(prix_personne).append(" euros par personne.\n");
                        messagePaiement.append("Donc au total, vous devrez payer ").append(prix_total).append(" euros. \n");
                    }

                    JOptionPane.showMessageDialog(null, messagePaiement.toString(), "Informations tarifaires", JOptionPane.INFORMATION_MESSAGE);

                    float acompte = prix_total * 0.1f;
                    float reste_a_payer = prix_total - acompte;

                    String messageAcompte = "un acompte de 10% est à payer maintenant, c'est à dire " + acompte + " euros. \n" +
                            "(sans quoi la réservation ne sera pas comptabilisée)\n" +
                            "Vous devrez régler le reste maximum 1 mois avant le début du circuit.\n" +
                            "/!\\ Si vous ne payez pas les 90% restant 1 mois avant le début du circuit,\n" +
                            " la réservation sera annulée et vous ne pourrez pas être remboursé /!\\ \n";

                    int resultPaiement = JOptionPane.showConfirmDialog(null, messageAcompte, "Validation du paiement", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                    
                    if (resultPaiement != JOptionPane.YES_OPTION) {
                        return false; // Annulation
                    }

                    JOptionPane.showMessageDialog(null, "\n Acompte correctement paye \n", "Paiement", JOptionPane.INFORMATION_MESSAGE);

                    LocalDate aujourdhui1 = LocalDate.now();
                    Date aujourdhui2 = Date.valueOf(aujourdhui1);

                    String inserer = "INSERT INTO reservation (statut, circuit, client, nb_places_reservees,date_reservation,montant_restant) VALUES (?,?,?,?,?,?);";
                    PreparedStatement ps5 = conn.prepareStatement(inserer);
                    ps5.setInt(2, id_circuit);
                    ps5.setString(3, c.getId_client());
                    ps5.setInt(4, choix);
                    ps5.setDate(5, aujourdhui2);

                    String messagePaiementComplet = "Voulez-vous payer le reste dès maintenant ?";
                    int resultPaiementComplet = JOptionPane.showConfirmDialog(null, messagePaiementComplet, "Paiement complet", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

                    if (resultPaiementComplet == JOptionPane.NO_OPTION) {
                        ps5.setInt(1, 0); //statut pas paye pour l'instant
                        ps5.setFloat(6, reste_a_payer);
                    } else {
                        ps5.setInt(1, 1); //statut paye tout paye
                        ps5.setFloat(6, 0);
                    }

                    ps5.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Réservation bien enregistrée ! ", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Mettre à jour le nombre de places disponibles dans le circuit
                    String updateCircuit = "UPDATE circuit SET nb_place = nb_place - ? WHERE id_circuit = ?";
                    PreparedStatement psUpdate = conn.prepareStatement(updateCircuit);
                    psUpdate.setInt(1, choix);
                    psUpdate.setInt(2, id_circuit);
                    psUpdate.executeUpdate();
                    
                    return true;

                } else { //s'il ne reste plus aucune place disponible
                    JOptionPane.showMessageDialog(null, "Il n'y a plus de places restantes pour ce circuit. Vous ne pouvez donc pas le réserver", "Indisponible", JOptionPane.WARNING_MESSAGE);
                    return false;
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Erreur : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            //à priori, on ne peut pas arriver dans cette partie du code
            Agent a = (Agent) p;
            JOptionPane.showMessageDialog(null, 
                "Vous êtes un agent, connectez vous en tant que client si vous voulez réserver un circuit" ,
                "Accès refusé", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    /**
     * Permet de payer le montant restant d'une réservation non encore complètement payée
     * @param id_reservation identifiant de la réservation dont on veut payer le montant restant
     * @param p client qui veut payer le montant restant
     * @param co connexion à la base de données
     * @return vrai si le paiement a bien été pris en compte, faux sinon
     */
    public static boolean paiement_restantGUI(int id_reservation, Personne p, Connection co) {
        //méthode GUI pour gérer le paiement du reste du montant
        if (p instanceof Client) {
            Client c = (Client) p;
            try {


                String requete1 = "select montant_restant, date_depart from reservation join circuit on circuit.id_circuit = reservation.circuit where id_reservation=? AND client=?;";
                PreparedStatement ps1 = co.prepareStatement(requete1);
                ps1.setInt(1, id_reservation);
                ps1.setString(2, c.getId_client());
                ResultSet rs1 = ps1.executeQuery();
                rs1.next();
                float reste_a_payer = rs1.getFloat(1);
                Date date_depart = rs1.getDate(2);
                LocalDate date_depart2 = date_depart.toLocalDate();
                long temps_restant = ChronoUnit.DAYS.between(LocalDate.now(), date_depart2.minusMonths(1));

                String message = "Il reste " + reste_a_payer + " euros a payer.\n" +
                        "Vous pouvez soit tout payer maintenant, soit ne rien faire.\n" +
                        "Il vous reste " + temps_restant + " jours pour payer ce qui reste avant que votre réservation ne soit annulée.";

                JOptionPane.showMessageDialog(null, message, "Informations paiement", JOptionPane.INFORMATION_MESSAGE);

                String messagePaiement = "Voulez-vous payer le reste dès maintenant ?";
                int resultPaiement = JOptionPane.showConfirmDialog(null, messagePaiement, "Paiement du reste", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

                if (resultPaiement == JOptionPane.NO_OPTION) {
                    return false;
                } else {
                    String requete2 = "UPDATE reservation SET montant_restant = 0, statut = 1 WHERE id_reservation=? AND client = ?;";
                    PreparedStatement ps2 = co.prepareStatement(requete2);
                    ps2.setInt(1, id_reservation);
                    ps2.setString(2, c.getId_client());

                    ps2.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Le paiement restant a bien été effectué !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    return true;
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Erreur : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        else {
            //à priori, on ne peut pas arriver dans cette partie du code
            Agent a = (Agent) p;
            JOptionPane.showMessageDialog(null,
                    "Vous êtes un agent, connectez vous en tant que client"," Accès refusé",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }


    }

    /**
     * Permet de vérifier si toutes les réservations faites par le client qui vient de se connecter
     * ont été entièrement payées, si ce n'est pas le cas, ouvre un pop up
     * @param id_client identifiant du client dont on veut faire la vérification
     * @param conn connexion à la base de données
     */
    public static void verifier_paiement_restantGUI(String id_client, Connection conn) {
        //méthode GUI pour vérifier les paiements des montants restants
        //pour envoyer une notification pour dire 'il faut que tu finisses de payer ces réservations'

        try {


            String requete = "select id_reservation from Reservation where client = ? and statut=0;";
            PreparedStatement ps = conn.prepareStatement(requete);
            ps.setString(1, id_client);
            ResultSet rs = ps.executeQuery();

            StringBuilder messageTotal = new StringBuilder();
            boolean aReservationsImpayees = false;

            while (rs.next()) {
                int id = rs.getInt("id_reservation");

                String requete2 = "select date_depart, montant_restant from Reservation join circuit on circuit.id_circuit= reservation.circuit where id_reservation=?;";
                PreparedStatement ps2 = conn.prepareStatement(requete2);
                ps2.setInt(1, id);
                ResultSet rs2 = ps2.executeQuery();
                if (rs2.next()) {
                    aReservationsImpayees = true;
                    LocalDate temps_restant = ((rs2.getDate("date_depart")).toLocalDate()).minusMonths(1);
                    float reste_a_payer = rs2.getFloat("montant_restant");

                    messageTotal.append("\n/!\\Votre réservation numéro ").append(id).append(" n'est pas encore payée complètement. \n");
                    messageTotal.append("Vous avez jusqu'au ").append(temps_restant).append(" pour payer les ").append(reste_a_payer).append(" euros restants.\n");
                    messageTotal.append("Pour payer le montant restant, allez dans 'voir mes reservations'. \n");
                }
            }

            if (aReservationsImpayees) {
                JOptionPane.showMessageDialog(null, messageTotal.toString(), "Réservations impayées", JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erreur SQL : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
/*
    public static void supprimer_reservation_impayeeGUI(String id_client, Connection co) {
        //méthode GUI pour supprimer les réservations impayées
        // a appeler quand un client se connecte pour dire : "ta réservation bidule a été supprimée"

        try {


            String requete1 = "select id_reservation from reservation join circuit on circuit.id_circuit=reservation.circuit where statut=0 and TIMESTAMPDIFF(MONTH, now(), date_depart)<1 and client = ?;";
            PreparedStatement ps1 = co.prepareStatement(requete1);
            ps1.setString(1, id_client);
            ResultSet rs1 = ps1.executeQuery();

            StringBuilder messageSuppression = new StringBuilder();
            boolean aReservationsSupprimees = false;

            while (rs1.next()) {
                int id = rs1.getInt("id_reservation");
                aReservationsSupprimees = true;

                String requete2 = "delete from reservation where id_reservation=?;";
                PreparedStatement ps2 = co.prepareStatement(requete2);
                ps2.setInt(1, id);
                ps2.executeUpdate();
                
                messageSuppression.append("\n/!\\Votre réservation numéro ").append(id);
                messageSuppression.append(" a été supprimée car vous n'avez pas payé dans le temps imparti.\n");
            }

            if (aReservationsSupprimees) {
                JOptionPane.showMessageDialog(null, messageSuppression.toString(), "Réservations supprimées", JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erreur SQL : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
*/

    /**
     * Permet de supprimer les réservations impayées d'un client en le prévenant
     * @param id_client identifiant du client dont on veut supprimer les réservations impayées
     * @param co connexion à la base de données
     */
    public static void supprimer_reservation_impayeeGUI(String id_client, Connection co) {
        //méthode GUI pour supprimer les réservations impayées
        // a appeler quand un client se connecte pour dire : "ta réservation bidule a été supprimée"

        try {

            //on appelle la procedure stockee mysql qui fait un select et un delete
            String requete_procedure = "{CALL supprimer_reservations_impayees_client(?)}";

            CallableStatement cs = co.prepareCall(requete_procedure);
            cs.setString(1, id_client);

            cs.execute();
            ResultSet rs1 = cs.getResultSet();


            StringBuilder messageSuppression = new StringBuilder();
            boolean aReservationsSupprimees = false;

            while (rs1.next()) {
                int id = rs1.getInt("id_reservation");
                aReservationsSupprimees = true;

                messageSuppression.append("\n/!\\Votre réservation numéro ").append(id);
                messageSuppression.append(" a été supprimée car vous n'avez pas payé dans le temps imparti.\n");
            }

            if (aReservationsSupprimees) {
                JOptionPane.showMessageDialog(null, messageSuppression.toString(), "Réservations supprimées", JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erreur SQL : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /*
    public static void supprimer_reservation_impayeeGUI() {
        //méthode GUI pour supprimer toutes les réservations impayées
        //a appeler si on veut faire un gros nettoyage mais le client ne sera pas prévenu que sa réservation a été supprimée
        try {
            Connection co = GestionBDD.getConnection();

            String requete1 = "select id_reservation from reservation join circuit on circuit.id_circuit=reservation.circuit where statut=0 and TIMESTAMPDIFF(MONTH, now(), date_depart)<1;";
            PreparedStatement ps1 = co.prepareStatement(requete1);
            ResultSet rs1 = ps1.executeQuery();

            int nbSupprimees = 0;
            while (rs1.next()) {
                int id = rs1.getInt("id_reservation");

                String requete2 = "delete from reservation where id_reservation=?;";
                PreparedStatement ps2 = co.prepareStatement(requete2);
                ps2.setInt(1, id);
                ps2.executeUpdate();
                nbSupprimees++;
            }

            JOptionPane.showMessageDialog(null, "Suppression de " + nbSupprimees + " réservation(s) impayée(s) confirmée(s).", "Suppression effectuée", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erreur SQL : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }*/

    /**
     * Permet à un client d'annuler une réservation qu'il a passée
     * @param id_reservation identifiant de la réservation que le client souhaite annuler
     * @param p client qui veut annuler une de ses réservations
     * @param co connexion à la base de données
     * @return vrai si l'annulation a bien été effectuée, faux sinon
     */
    public static boolean annuler_reservationGUI(int id_reservation, Personne p,  Connection co) {
        //méthode GUI pour annuler une réservation
        if (p instanceof Client){
            Client c = (Client) p;
            try {


                // afficher les informations de la réservation
                String requete_info = "SELECT r.id_reservation, r.statut, r.montant_restant, r.nb_places_reservees, r.circuit, c.id_circuit, c.ville_depart, c.ville_arrivee " +
                        "FROM reservation r " +
                        "JOIN circuit c ON r.circuit = c.id_circuit " +
                        "WHERE r.id_reservation = ? AND r.client = ?";
                PreparedStatement ps_info = co.prepareStatement(requete_info);
                ps_info.setInt(1, id_reservation);
                ps_info.setString(2, c.getId_client());
                ResultSet rs_info = ps_info.executeQuery();

                if (rs_info.next()) {
                    boolean statut = rs_info.getBoolean("statut");
                    float montant_restant = rs_info.getFloat("montant_restant");
                    int nb_places_reservees = rs_info.getInt("nb_places_reservees");
                    int id_circuit = rs_info.getInt("circuit");
                    String circuit_info = rs_info.getString("ville_depart") + " → " + rs_info.getString("ville_arrivee");

                    String message = "Êtes-vous sûr de vouloir annuler cette réservation ?\n\n" +
                            "Circuit : " + circuit_info + "\n" +
                            "Statut : " + (statut ? "Payée" : "Non payée") + "\n" +
                            "Montant à payer : " + montant_restant + "€\n\n" +
                            "Cette action est irréversible.";

                    int result = JOptionPane.showConfirmDialog(null, message, "Confirmation d'annulation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                    if (result == JOptionPane.YES_OPTION) {
                        // supprimer la réservation
                        String requete_delete = "DELETE FROM reservation WHERE id_reservation = ? AND client=?";
                        PreparedStatement ps_delete = co.prepareStatement(requete_delete);
                        ps_delete.setInt(1, id_reservation);
                        ps_delete.setString(2, c.getId_client());
                        ps_delete.executeUpdate();

                        // mettre à jour le nombre de places disponibles dans le circuit
                        String updateCircuit = "UPDATE circuit SET nb_place = nb_place + ? WHERE id_circuit = ?";
                        PreparedStatement psUpdate = co.prepareStatement(updateCircuit);
                        psUpdate.setInt(1, nb_places_reservees);
                        psUpdate.setInt(2, id_circuit);
                        psUpdate.executeUpdate();

                        JOptionPane.showMessageDialog(null, "Réservation annulée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                        return true;
                    }
                }

                return false;

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Erreur SQL : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        else {
            //à priori, on ne peut pas arriver dans cette partie du code
            Agent a = (Agent) p;
            JOptionPane.showMessageDialog(null,
                    "Vous êtes un agent, connectez vous en tant que client"," Accès refusé",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

    }

}
