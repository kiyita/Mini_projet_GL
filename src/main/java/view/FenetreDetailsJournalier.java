package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Classe d'affichage pour les détails des déplacements journaliers
 */
public class FenetreDetailsJournalier extends JDialog {
    private int id_journee;

    /**
     *
     * @param parent
     * @param id_journee
     */
    public FenetreDetailsJournalier(JFrame parent, int id_journee) {
        super(parent, "Détails Journée", true);
        this.id_journee = id_journee;
        setSize(600, 400);
        setLocationRelativeTo(parent);
        creerInterface();
    }

    /**
     *
     */
    private void creerInterface() {
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));
        textArea.setText(afficherDetailsJournee());

        add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnFermer = new JButton("Fermer");
        btnFermer.addActionListener(e -> setVisible(false));
        panelBoutons.add(btnFermer);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    /**
     *
     * @return
     */
    private String afficherDetailsJournee() {
        StringBuilder sb = new StringBuilder();
        try {
            gestionnaire.GestionBDD gestionBDD = new gestionnaire.GestionBDD();
            Connection conn = gestionnaire.GestionBDD.getConnection();

            String displaceQuery = "SELECT num_journee, heure_depart, ville_depart, heure_arrivee, ville_arrivee " +
                    "FROM deplacementjournalier WHERE id_journee = ?";

            PreparedStatement displaceStmt = conn.prepareStatement(displaceQuery);
            displaceStmt.setInt(1, id_journee);
            ResultSet displaceRs = displaceStmt.executeQuery();

            if (displaceRs.next()) {
                sb.append("\n=== DÉTAILS DE LA JOURNÉE ").append(displaceRs.getInt("num_journee")).append(" ===\n\n");
                sb.append("Départ: ").append(displaceRs.getString("heure_depart")).append(" de ").append(displaceRs.getString("ville_depart")).append("\n");
                sb.append("Arrivée: ").append(displaceRs.getString("heure_arrivee")).append(" à ").append(displaceRs.getString("ville_arrivee")).append("\n");

                String hotelDepartQuery = "SELECT hotel.nom_ville, nom_hotel, nb_etoiles FROM hotel JOIN Ville ON hotel.nom_ville = Ville.hotel_nom_ville WHERE Ville.nom = ?";
                PreparedStatement hotelDepartStmt = conn.prepareStatement(hotelDepartQuery);
                hotelDepartStmt.setString(1, displaceRs.getString("ville_depart"));
                ResultSet hotelDepartRs = hotelDepartStmt.executeQuery();

                sb.append("\nHôtels à ").append(displaceRs.getString("ville_depart")).append(":\n");
                while (hotelDepartRs.next()) {
                    sb.append("  - ").append(hotelDepartRs.getString("nom_hotel")).append(" (").append(hotelDepartRs.getInt("nb_etoiles")).append("★)\n");
                }

                String hotelArriveeQuery = "SELECT hotel.nom_ville, nom_hotel, nb_etoiles FROM hotel JOIN Ville ON hotel.nom_ville = Ville.hotel_nom_ville WHERE Ville.nom = ?";
                PreparedStatement hotelArriveeStmt = conn.prepareStatement(hotelArriveeQuery);
                hotelArriveeStmt.setString(1, displaceRs.getString("ville_arrivee"));
                ResultSet hotelArriveeRs = hotelArriveeStmt.executeQuery();

                sb.append("\nHôtels à ").append(displaceRs.getString("ville_arrivee")).append(":\n");
                while (hotelArriveeRs.next()) {
                    sb.append("  - ").append(hotelArriveeRs.getString("nom_hotel")).append(" (").append(hotelArriveeRs.getInt("nb_etoiles")).append("★)\n");
                }
            }

        } catch (SQLException e) {
            sb.append("Erreur lors de l'affichage des détails de la journée\n");
            e.printStackTrace();
        }
        return sb.toString();
    }
}