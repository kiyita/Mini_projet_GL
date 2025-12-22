package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import gestionnaire.GestionBDD;
import model.DeplacementJournalier;

public class FenetreModificationCircuit extends JDialog {
    private JComboBox<String> comboCircuits;
    private JComboBox<String> comboJournees;
    private int id_circuit_selectionne = -1;
    private int id_journee_selectionne = -1;
    private boolean validee = false;

    public FenetreModificationCircuit(JFrame parent) {
        super(parent, "Modification d'un circuit", true);
        setSize(500, 300);
        setLocationRelativeTo(parent);
        creerInterface();
    }

    private void creerInterface() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Sélectionnez le circuit :"));
        comboCircuits = new JComboBox<>();
        chargerCircuits();
        comboCircuits.addActionListener(e -> {
            String selected = (String) comboCircuits.getSelectedItem();
            if (selected != null) {
                id_circuit_selectionne = Integer.parseInt(selected.split(" ")[1]);
                chargerJournees();
            }
        });
        panel.add(comboCircuits);

        panel.add(new JLabel("Sélectionnez la journée à modifier :"));
        comboJournees = new JComboBox<>();
        panel.add(comboJournees);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnValider = new JButton("Modifier");
        JButton btnAnnuler = new JButton("Annuler");

        btnValider.addActionListener(e -> valider());
        btnAnnuler.addActionListener(e -> annuler());

        panelBoutons.add(btnValider);
        panelBoutons.add(btnAnnuler);

        add(panel, BorderLayout.CENTER);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    private void chargerCircuits() {
        try {
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT id_circuit, ville_depart, ville_arrivee, date_depart, prix_personne FROM circuit ORDER BY date_depart";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String item = "ID: " + rs.getInt("id_circuit") + " | " +
                        rs.getString("ville_depart") + " -> " + rs.getString("ville_arrivee");
                comboCircuits.addItem(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void chargerJournees() {
        comboJournees.removeAllItems();
        try {
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT id_journee, num_journee FROM deplacementjournalier WHERE circuit_id_circuit = ? ORDER BY num_journee";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id_circuit_selectionne);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                comboJournees.addItem("Journée " + rs.getInt("num_journee") + " (ID: " + rs.getInt("id_journee") + ")");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void valider() {
        if (id_circuit_selectionne == -1 || comboJournees.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un circuit et une journée!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Extraire l'id_journee depuis la sélection
        String selected = (String) comboJournees.getSelectedItem();
        try {
            id_journee_selectionne = Integer.parseInt(selected.split("ID: ")[1].split("\\)")[0]);
            
            // Récupérer les informations actuelles de la journée
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT heure_depart, heure_arrivee, num_journee, ville_depart as old_ville_depart, ville_arrivee as old_ville_arrivee FROM deplacementjournalier WHERE id_journee = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id_journee_selectionne);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                LocalDate date_journee = rs.getObject("heure_depart", java.sql.Timestamp.class).toLocalDateTime().toLocalDate();
                int num_journee = rs.getInt("num_journee");
                String old_ville_depart = rs.getString("old_ville_depart");
                String old_ville_arrivee = rs.getString("old_ville_arrivee");
                
                // Ouvrir la fenêtre de modification avec FenetreCreationJournee
                FenetreCreationJournee dialogJournee = new FenetreCreationJournee(this, num_journee, date_journee);
                dialogJournee.setVisible(true);
                
                if (dialogJournee.estValidee()) {
                    DeplacementJournalier deplacement = dialogJournee.getDeplacementCreee();
                    if (deplacement != null) {
                        // Mettre à jour la journée en base de données
                        String updateQuery = "UPDATE deplacementjournalier SET heure_depart = ?, ville_depart = ?, heure_arrivee = ?, ville_arrivee = ? WHERE id_journee = ?";
                        PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                        updateStmt.setObject(1, deplacement.getDate_depart());
                        updateStmt.setString(2, deplacement.getVille_depart().getNom());
                        updateStmt.setObject(3, deplacement.getDate_arrivee());
                        updateStmt.setString(4, deplacement.getVille_arrivee().getNom());
                        updateStmt.setInt(5, id_journee_selectionne);
                        updateStmt.executeUpdate();
                        
                        // Vérifier et mettre à jour le circuit si nécessaire
                        majCircuitSiNecessaire(conn, id_circuit_selectionne, num_journee, old_ville_depart, old_ville_arrivee, 
                                             deplacement.getVille_depart().getNom(), deplacement.getVille_arrivee().getNom());
                        
                        JOptionPane.showMessageDialog(this, "Journée modifiée avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                        validee = true;
                        setVisible(false);
                    }
                }
            }
        } catch (SQLException | NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la modification: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void majCircuitSiNecessaire(Connection conn, int id_circuit, int num_journee, String old_ville_dep, String old_ville_arr, String new_ville_dep, String new_ville_arr) {
        try {
            // Récupérer le nombre total de journées du circuit
            String countQuery = "SELECT MAX(num_journee) as max_journee FROM deplacementjournalier WHERE circuit_id_circuit = ?";
            PreparedStatement countStmt = conn.prepareStatement(countQuery);
            countStmt.setInt(1, id_circuit);
            ResultSet countRs = countStmt.executeQuery();
            
            int max_journee = 0;
            if (countRs.next()) {
                max_journee = countRs.getInt("max_journee");
            }
            
            // Si c'est la première journée et la ville de départ a changé
            if (num_journee == 1 && !old_ville_dep.equals(new_ville_dep)) {
                String updateCircuitQuery = "UPDATE circuit SET ville_depart = ? WHERE id_circuit = ?";
                PreparedStatement updateCircuitStmt = conn.prepareStatement(updateCircuitQuery);
                updateCircuitStmt.setString(1, new_ville_dep);
                updateCircuitStmt.setInt(2, id_circuit);
                updateCircuitStmt.executeUpdate();
            }
            
            // Si c'est la dernière journée et la ville d'arrivée a changé
            if (num_journee == max_journee && !old_ville_arr.equals(new_ville_arr)) {
                String updateCircuitQuery = "UPDATE circuit SET ville_arrivee = ? WHERE id_circuit = ?";
                PreparedStatement updateCircuitStmt = conn.prepareStatement(updateCircuitQuery);
                updateCircuitStmt.setString(1, new_ville_arr);
                updateCircuitStmt.setInt(2, id_circuit);
                updateCircuitStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void annuler() {
        validee = false;
        setVisible(false);
    }

    public boolean estValidee() {
        return validee;
    }
}