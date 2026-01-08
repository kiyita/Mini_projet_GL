package gestionnaire;

import model.Circuit;
import model.Ville;
import model.DeplacementJournalier;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Classe permettant la gestion des circuits avec l'affichage et le tri des circuits, la création,
 * modification et suppression des circuits ou encore des villes associées
 */
public class GestionCircuits {

    //METHODES



/////////////////////////////////////////////////////////////////////////////////////

    /**
     * Permet de trier les circuits en fonction des paramètres demandés par l'utilisateur
     * @param date_depart date du départ du circuit voulue, peut être vide
     * @param date_arrivee date d'arrivée du circuit voulue, peut être vide
     * @param pays_depart pays de départ du circuit voulu, peut être vide
     * @param ville_depart ville de départ du circuit voulue, peut être vide
     * @param pays_arrivee pays d'arrivée du circuit voulu, peut être vide
     * @param ville_arrivee ville d'arrivée du circuit voulue, peut être vide
     * @param nb_personnes nombre de places que le client veut potentiellement réserver pour le circuit voulu
     * @param conn connexion à la base de données
     * @param parent fenêtre d'affichage Swing
     * @return liste des circuits correspondants aux paramètres demandés par l'utilisateur
     */
    public static ArrayList<Circuit> filtrage_circuitsGUI(String date_depart, String date_arrivee, String pays_depart, String ville_depart, String pays_arrivee, String ville_arrivee, int nb_personnes, Connection conn, Component parent) {
        ArrayList<Circuit> circuits = new ArrayList<>();

        try {


            // construire requête SQL
            StringBuilder query = new StringBuilder(
                "SELECT DISTINCT c.id_circuit, c.ville_depart, c.ville_arrivee, c.nb_place, " +
                "c.date_depart, c.date_arrivee, c.prix_personne, " +
                "v_depart.nom AS ville_depart_nom, v_depart.pays AS pays_depart, " +
                "v_arrivee.nom AS ville_arrivee_nom, v_arrivee.pays AS pays_arrivee " +
                "FROM circuit c " +
                "JOIN ville v_depart ON c.ville_depart = v_depart.nom " +
                "JOIN ville v_arrivee ON c.ville_arrivee = v_arrivee.nom " +
                "LEFT JOIN deplacementjournalier dj ON c.id_circuit = dj.circuit_id_circuit " +
                "WHERE 1=1"
            );

            // ajout conditions filtre
            if (!date_depart.isEmpty()) {
                query.append(" AND DATE(c.date_depart) = '").append(date_depart).append("'");
            }
            if (!date_arrivee.isEmpty()) {
                query.append(" AND DATE(c.date_arrivee) = '").append(date_arrivee).append("'");
            }
            if (!pays_depart.isEmpty()) {
                query.append(" AND v_depart.pays = '").append(pays_depart).append("'");
            }
            if (!ville_depart.isEmpty()) {
                query.append(" AND v_depart.nom = '").append(ville_depart).append("'");
            }
            if (!pays_arrivee.isEmpty()) {
                query.append(" AND v_arrivee.pays = '").append(pays_arrivee).append("'");
            }
            if (!ville_arrivee.isEmpty()) {
                query.append(" AND v_arrivee.nom = '").append(ville_arrivee).append("'");
            }
            if (nb_personnes > 0) {
                query.append(" AND c.nb_place >= ").append(nb_personnes);
            }

            PreparedStatement stmt = conn.prepareStatement(query.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id_circuit = rs.getInt("id_circuit");
                String ville_dep_nom = rs.getString("ville_depart_nom");
                String ville_arr_nom = rs.getString("ville_arrivee_nom");
                String pays_dep = rs.getString("pays_depart");
                String pays_arr = rs.getString("pays_arrivee");
                int nb_place = rs.getInt("nb_place");
                LocalDateTime date_dep = rs.getTimestamp("date_depart").toLocalDateTime();
                LocalDateTime date_arr = rs.getTimestamp("date_arrivee").toLocalDateTime();
                int prix_personne = rs.getInt("prix_personne");

                // creer les objets Ville comme dans l'original
                Ville v_depart = new Ville(pays_dep, null, ville_dep_nom);
                Ville v_arrivee = new Ville(pays_arr, null, ville_arr_nom);

                // récup les déplacements journaliers pour ce circuit
                ArrayList<DeplacementJournalier> deplacements = new ArrayList<>();
                String query_deplacements = "SELECT * FROM deplacementjournalier WHERE circuit_id_circuit = ?";
                PreparedStatement stmt_deplacements = conn.prepareStatement(query_deplacements);
                stmt_deplacements.setInt(1, id_circuit);
                ResultSet rs_deplacements = stmt_deplacements.executeQuery();

                while (rs_deplacements.next()) {
                    int jour = rs_deplacements.getInt("num_journee");
                    String ville_dep_j = rs_deplacements.getString("ville_depart");
                    String ville_arr_j = rs_deplacements.getString("ville_arrivee");
                    LocalDateTime heure_dep = rs_deplacements.getTimestamp("heure_depart").toLocalDateTime();
                    LocalDateTime heure_arr = rs_deplacements.getTimestamp("heure_arrivee").toLocalDateTime();

                    DeplacementJournalier dj = new DeplacementJournalier(jour, jour, heure_dep, heure_arr,
                        new Ville(ville_dep_j), new Ville(ville_arr_j));
                    deplacements.add(dj);
                }

                Circuit circuit = new Circuit(id_circuit, v_depart, v_arrivee, nb_place, deplacements, date_dep, date_arr, prix_personne);
                circuits.add(circuit);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Erreur lors de la recherche de circuits: " + e.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }

        return circuits;
    }


    /**
     * Permet de créer un nouveau circuit selon les critères donnés par l'utilisateur
     * @param nb_places nombre de places initiales pour le circuit
     * @param prix_personne prix par personne pour le circuit
     * @param liste_deplacements liste des déplacements journaliers pour le circuit
     * @param conn connexion à la base de données
     * @param parent fenêtre d'affichage Swing
     * @return vrai si la création a réussi, faux en cas d'erreur
     */
    public static boolean creation_circuitGUI(int nb_places, int prix_personne,
        ArrayList<DeplacementJournalier> liste_deplacements, Connection conn, Component parent) {
        try {


            // villes départ et arrivée
            String ville_depart_circuit = liste_deplacements.get(0).getVille_depart().getNom();
            String ville_arrivee_circuit = liste_deplacements.get(liste_deplacements.size() - 1).getVille_arrivee().getNom();

            // dates départ et arrivée
            LocalDateTime date_depart_circuit = liste_deplacements.get(0).getDate_depart();
            LocalDateTime date_arrivee_circuit = liste_deplacements.get(liste_deplacements.size() - 1).getDate_arrivee();

            // insertion du circuit
            String circuitQuery = "INSERT INTO circuit (ville_depart, ville_arrivee, nb_place, date_depart, date_arrivee, prix_personne) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement circuitStmt = conn.prepareStatement(circuitQuery, PreparedStatement.RETURN_GENERATED_KEYS);
            circuitStmt.setString(1, ville_depart_circuit);
            circuitStmt.setString(2, ville_arrivee_circuit);
            circuitStmt.setInt(3, nb_places);
            circuitStmt.setObject(4, date_depart_circuit);
            circuitStmt.setObject(5, date_arrivee_circuit);
            circuitStmt.setDouble(6, prix_personne);
            circuitStmt.executeUpdate();

            // récup id circuit créé
            ResultSet generatedKeys = circuitStmt.getGeneratedKeys();
            int id_circuit = 0;
            if (generatedKeys.next()) {
                id_circuit = generatedKeys.getInt(1);
            }

            // insertion déplacements journaliers
            String displaceQuery = "INSERT INTO deplacementjournalier (num_journee, heure_depart, ville_depart, heure_arrivee, ville_arrivee, circuit_id_circuit) VALUES (?, ?, ?, ?, ?, ?)";
            for (DeplacementJournalier deplacement : liste_deplacements) {
                PreparedStatement displaceStmt = conn.prepareStatement(displaceQuery);
                displaceStmt.setInt(1, deplacement.getNum_journee());
                displaceStmt.setObject(2, deplacement.getDate_depart());
                displaceStmt.setString(3, deplacement.getVille_depart().getNom());
                displaceStmt.setObject(4, deplacement.getDate_arrivee());
                displaceStmt.setString(5, deplacement.getVille_arrivee().getNom());
                displaceStmt.setInt(6, id_circuit);
                displaceStmt.executeUpdate();
            }

            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Erreur lors de la création du circuit: " + e.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Permet de supprimer un circuit en ayant son identifiant
     * @param id_circuit identifiant du circuit à supprimer
     * @param conn connexion à la base de données
     * @param parent fenêtre d'affichage Swing
     * @return vrai si la suppression a bien été effectuée, faux sinon
     */
    public static boolean suppression_circuitGUI(int id_circuit, Connection conn, Component parent) {
        try {


            //ca marche mais normalement ya pas besoin de ca grace a ON DELETE CASCADE
            // supprimer d'abord les déplacements associés
            String deleteDisplaceQuery = "DELETE FROM deplacementjournalier WHERE circuit_id_circuit = ?";
            PreparedStatement deleteDisplaceStmt = conn.prepareStatement(deleteDisplaceQuery);
            deleteDisplaceStmt.setInt(1, id_circuit);
            deleteDisplaceStmt.executeUpdate();

            // supprimer le circuit
            String deleteCircuitQuery = "DELETE FROM circuit WHERE id_circuit = ?";
            PreparedStatement deleteCircuitStmt = conn.prepareStatement(deleteCircuitQuery);
            deleteCircuitStmt.setInt(1, id_circuit);
            int rowsAffected = deleteCircuitStmt.executeUpdate();

            return rowsAffected > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Erreur lors de la suppression du circuit: " + e.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }


    /**
     * Permet de supprimer tous les circuits ayant déjà commencé
     * @param parent fenêtre d'affichage Swing
     * @param co connexion à la base de données
     */
    public static void supprimer_circuits_passes(Component parent, Connection co) {
        try {
            String sql = "{CALL supprimer_circuits_passes()}";
            //on supprime les circuits qui sont deja commence grace a la procedure stockee
            try (CallableStatement stmt = co.prepareCall(sql)) {
                stmt.execute();
            }
        }catch(SQLException e ){
            //faut prier pour ne jamais arriver la parce que c'est etrange pour un client de savoir ca
            JOptionPane.showMessageDialog(parent, "Erreur lors de la suppression des circuits passés: " + e.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }

    }





    /**
     * Permet de modifier un circuit en remplaçant un déplacement journalier par un autre
     * @param id_circuit identifiant du circuit à modifier
     * @param num_journee numéro de la journée à changer
     * @param nouveau_deplacement déplacement journalier remplaçant l'ancien
     * @param conn connexion à la base de données
     * @param parent fenêtre d'affichage Swing
     * @return vrai si la modification a bien été effectuée, faux sinon
     */
    public static boolean modification_circuitGUI(int id_circuit, int num_journee,
        DeplacementJournalier nouveau_deplacement, Connection conn, Component parent) {
        try {


            // maj journée
            String updateQuery = "UPDATE deplacementjournalier SET heure_depart = ?, ville_depart = ?, " +
                    "heure_arrivee = ?, ville_arrivee = ? WHERE circuit_id_circuit = ? AND num_journee = ?";
            PreparedStatement stmt = conn.prepareStatement(updateQuery);
            stmt.setObject(1, nouveau_deplacement.getDate_depart());
            stmt.setString(2, nouveau_deplacement.getVille_depart().getNom());
            stmt.setObject(3, nouveau_deplacement.getDate_arrivee());
            stmt.setString(4, nouveau_deplacement.getVille_arrivee().getNom());
            stmt.setInt(5, id_circuit);
            stmt.setInt(6, num_journee);

            int rowsAffected = stmt.executeUpdate();
            
            // modification réussie, vérifier si c'est la première ou dernière journée
            if (rowsAffected > 0) {
                // nombre total de journées du circuit
                String countQuery = "SELECT MAX(num_journee) as nb_journees FROM deplacementjournalier WHERE circuit_id_circuit = ?";
                PreparedStatement countStmt = conn.prepareStatement(countQuery);
                countStmt.setInt(1, id_circuit);
                ResultSet rs = countStmt.executeQuery();
                
                int nb_journees = 0;
                if (rs.next()) {
                    nb_journees = rs.getInt("nb_journees");
                }
                
                // première journée, mettre à jour le circuit (ville_depart, date_depart)
                if (num_journee == 1) {
                    String updateCircuitQuery = "UPDATE circuit SET ville_depart = ?, date_depart = ? WHERE id_circuit = ?";
                    PreparedStatement updateCircuitStmt = conn.prepareStatement(updateCircuitQuery);
                    updateCircuitStmt.setString(1, nouveau_deplacement.getVille_depart().getNom());
                    updateCircuitStmt.setObject(2, nouveau_deplacement.getDate_depart());
                    updateCircuitStmt.setInt(3, id_circuit);
                    updateCircuitStmt.executeUpdate();
                }
                
                // dernière journée, mettre à jour le circuit (ville_arrivee, date_arrivee)
                if (num_journee == nb_journees) {
                    String updateCircuitQuery = "UPDATE circuit SET ville_arrivee = ?, date_arrivee = ? WHERE id_circuit = ?";
                    PreparedStatement updateCircuitStmt = conn.prepareStatement(updateCircuitQuery);
                    updateCircuitStmt.setString(1, nouveau_deplacement.getVille_arrivee().getNom());
                    updateCircuitStmt.setObject(2, nouveau_deplacement.getDate_arrivee());
                    updateCircuitStmt.setInt(3, id_circuit);
                    updateCircuitStmt.executeUpdate();
                }
            }
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Erreur lors de la modification du circuit: " + e.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Permet de créer une nouvelle ville dans la base de données avec l'hôtel associé
     * @param nom_ville nom de la ville a créer
     * @param pays nom du pays dans lequel se situe la ville
     * @param nom_hotel nom de l'hôtel associé à la ville
     * @param nb_etoiles nombre d'étoiles de l'hôtel
     * @param conn connexion à la base de données
     * @param parent fenêtre d'affichage Swing
     * @return l'objet ville de la ville nouvellement créée, null si échec de la création de la ville
     */
    public static Ville creation_villeGUI(String nom_ville, String pays, String nom_hotel, int nb_etoiles, Connection conn, Component parent) {
        try {

            
            // creer hotel d'abord
            String queryHotel = "INSERT INTO hotel (nom_ville, nom_hotel, nb_etoiles) VALUES (?, ?, ?)";
            PreparedStatement stmtHotel = conn.prepareStatement(queryHotel, PreparedStatement.RETURN_GENERATED_KEYS);
            stmtHotel.setString(1, nom_ville);
            stmtHotel.setString(2, nom_hotel);
            stmtHotel.setInt(3, nb_etoiles);
            stmtHotel.executeUpdate();

            // creer ville APRES hotel
            String queryVille = "INSERT INTO ville (nom, pays, hotel_nom_ville) VALUES (?, ?, ?)";
            PreparedStatement stmtVille = conn.prepareStatement(queryVille);
            stmtVille.setString(1, nom_ville);
            stmtVille.setString(2, pays);
            stmtVille.setString(3, nom_ville);  // Doit être le nom_ville (nom de la ville) (clé étrangère vers hotel.nom_ville)
            stmtVille.executeUpdate();

            // creer objet ville
            model.Hotel hotel = new model.Hotel(nom_ville, nom_hotel, nb_etoiles);
            return new Ville(pays, hotel, nom_ville);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Erreur lors de la création de la ville/hôtel: " + e.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /**
     * Permet de vérifier l'existence d'une ville dans la base de données et de la renvoyer le cas échéant
     * @param nomVille nom de la ville à rechercher
     * @param conn connexion à la base de données
     * @param parent fenêtre d'affichage Swing
     * @return l'objet ville de la ville recherchée, null si la ville n'existe pas ou en cas d'erreur
     */
    public static Ville verifierEtChargerVilleGUI(String nomVille, Connection conn, Component parent) {
        try {

            String checkQuery = "SELECT nom, pays, hotel_nom_ville FROM ville WHERE nom = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, nomVille);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // charger la ville qui existe
                String pays_ville = rs.getString("pays");
                String hotel_ville = rs.getString("hotel_nom_ville");
                return new Ville(pays_ville, new model.Hotel(hotel_ville), nomVille);
            } else {
                // existe pas
                return null;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Erreur lors de la vérification de la ville: " + e.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /**
     * Permet d'obtenir la liste complète de tous les circuits dans la base de données
     * @param conn connexion à la base de données
     * @return liste de tous les circuits dans la base de données
     */
    public static ArrayList<Circuit> obtenirTousLesCircuitsGUI(Connection conn) {
        ArrayList<Circuit> circuits = new ArrayList<>();
        try {

            String query = "SELECT id_circuit, ville_depart, ville_arrivee, date_depart, prix_personne FROM circuit ORDER BY date_depart";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id_circuit = rs.getInt("id_circuit");
                String ville_depart = rs.getString("ville_depart");
                String ville_arrivee = rs.getString("ville_arrivee");
                LocalDateTime date_depart = rs.getTimestamp("date_depart").toLocalDateTime();
                int prix_personne = rs.getInt("prix_personne");

                Ville v_depart = new Ville(ville_depart);
                Ville v_arrivee = new Ville(ville_arrivee);
                
                Circuit circuit = new Circuit(id_circuit, v_depart, v_arrivee, 0, new ArrayList<>(), date_depart, date_depart, prix_personne);
                circuits.add(circuit);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return circuits;
    }

    /**
     * Permet de récupérer les numéros des journées composant un circuit
     * @param id_circuit identifiant du circuit dont on veut les journées
     * @param conn connexion à la base de données
     * @return liste des numéros des journées du circuit voulu
     */
    public static ArrayList<Integer> obtenirJourneesCircuitGUI(int id_circuit, Connection conn) {
        ArrayList<Integer> journees = new ArrayList<>();
        try {

            String query = "SELECT num_journee FROM deplacementjournalier WHERE circuit_id_circuit = ? ORDER BY num_journee";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id_circuit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                journees.add(rs.getInt("num_journee"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return journees;
    }

    /**
     * Permet d'obtenir la date et l'heure d'une journée dans un circuit précis
     * @param id_circuit identifiant du circuit dont on veut la date et l'heure d'une journée
     * @param num_journee numéro de la journée dans le circuit dont on veut les informations
     * @param conn connexion à la base de données
     * @param parent fenêtre d'affichage Swing
     * @return date et heure de la journée du circuit voulu
     */
    public static java.time.LocalDate obtenirDateJourneeGUI(int id_circuit, int num_journee, Connection conn, Component parent) {
        try {

            String query = "SELECT DATE(heure_depart) as date_journee FROM deplacementjournalier WHERE circuit_id_circuit = ? AND num_journee = ? LIMIT 1";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id_circuit);
            stmt.setInt(2, num_journee);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDate("date_journee").toLocalDate();
            } else {
                JOptionPane.showMessageDialog(parent, "Aucune journée trouvée pour ce circuit et cette date.", "Données manquantes", JOptionPane.WARNING_MESSAGE);
                return null;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Erreur lors de la récupération de la date: " + e.getMessage(), "Erreur SQL", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}