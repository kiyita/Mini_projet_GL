package gestionnaire;

import model.Circuit;
import model.Ville;
import model.DeplacementJournalier;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class GestionCircuits {

    //METHODES

    @Override
    public String toString() {
        return "GestionCircuits{}";
    }

/////////////////////////////////////////////////////////////////////////////////////

public static ArrayList<Circuit> filtrage_circuitsGUI(String date_depart, String date_arrivee, String pays_depart, String ville_depart, String pays_arrivee, String ville_arrivee, int nb_personnes) {
    ArrayList<Circuit> circuits = new ArrayList<>();

    try {
        Connection conn = GestionBDD.getConnection();
        
        // Construire la requête dynamiquement selon les filtres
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

        // Ajouter les conditions de filtre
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

            // Créer les objets Ville comme dans l'original
            Ville v_depart = new Ville(pays_dep, null, ville_dep_nom);
            Ville v_arrivee = new Ville(pays_arr, null, ville_arr_nom);

            // Récupérer les déplacements journaliers pour ce circuit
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
        e.printStackTrace();
    }

    return circuits;
}


    // Méthode GUI pour créer un circuit
    public static boolean creation_circuitGUI(int nb_places, double prix_personne,
                                              ArrayList<DeplacementJournalier> liste_deplacements) {
        try {
            Connection conn = GestionBDD.getConnection();

            // Villes départ et arrivée
            String ville_depart_circuit = liste_deplacements.get(0).getVille_depart().getNom();
            String ville_arrivee_circuit = liste_deplacements.get(liste_deplacements.size() - 1).getVille_arrivee().getNom();

            // Dates départ et arrivée
            LocalDateTime date_depart_circuit = liste_deplacements.get(0).getDate_depart();
            LocalDateTime date_arrivee_circuit = liste_deplacements.get(liste_deplacements.size() - 1).getDate_arrivee();

            // Insertion du circuit
            String circuitQuery = "INSERT INTO circuit (ville_depart, ville_arrivee, nb_place, date_depart, date_arrivee, prix_personne) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement circuitStmt = conn.prepareStatement(circuitQuery, PreparedStatement.RETURN_GENERATED_KEYS);
            circuitStmt.setString(1, ville_depart_circuit);
            circuitStmt.setString(2, ville_arrivee_circuit);
            circuitStmt.setInt(3, nb_places);
            circuitStmt.setObject(4, date_depart_circuit);
            circuitStmt.setObject(5, date_arrivee_circuit);
            circuitStmt.setDouble(6, prix_personne);
            circuitStmt.executeUpdate();

            // Récupérer l'ID du circuit créé
            ResultSet generatedKeys = circuitStmt.getGeneratedKeys();
            int id_circuit = 0;
            if (generatedKeys.next()) {
                id_circuit = generatedKeys.getInt(1);
            }

            // Insertion des déplacements journaliers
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
            e.printStackTrace();
            return false;
        }
    }

    // Méthode GUI pour supprimer un circuit
    public static boolean suppression_circuitGUI(int id_circuit) {
        try {
            Connection conn = GestionBDD.getConnection();

            // Supprimer d'abord les déplacements associés
            String deleteDisplaceQuery = "DELETE FROM deplacementjournalier WHERE circuit_id_circuit = ?";
            PreparedStatement deleteDisplaceStmt = conn.prepareStatement(deleteDisplaceQuery);
            deleteDisplaceStmt.setInt(1, id_circuit);
            deleteDisplaceStmt.executeUpdate();

            // Supprimer le circuit
            String deleteCircuitQuery = "DELETE FROM circuit WHERE id_circuit = ?";
            PreparedStatement deleteCircuitStmt = conn.prepareStatement(deleteCircuitQuery);
            deleteCircuitStmt.setInt(1, id_circuit);
            int rowsAffected = deleteCircuitStmt.executeUpdate();

            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Méthode GUI pour modifier un déplacement d'un circuit
    public static boolean modification_circuitGUI(int id_circuit, int num_journee,
                                                  DeplacementJournalier nouveau_deplacement) {
        try {
            Connection conn = GestionBDD.getConnection();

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
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}