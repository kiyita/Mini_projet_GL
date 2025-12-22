package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import gestionnaire.GestionBDD;

public class FenetreSuppressionCircuit extends JDialog {
    private JComboBox<String> comboCircuits;
    private int id_circuit_selectionne = -1;
    private boolean validee = false;

    public FenetreSuppressionCircuit(JFrame parent) {
        super(parent, "Suppression d'un circuit", true);
        setSize(450, 250);
        setLocationRelativeTo(parent);
        creerInterface();
    }

    private void creerInterface() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Sélectionnez le circuit à supprimer :"));

        comboCircuits = new JComboBox<>();
        chargerCircuits();
        comboCircuits.addActionListener(e -> {
            String selected = (String) comboCircuits.getSelectedItem();
            if (selected != null) {
                id_circuit_selectionne = Integer.parseInt(selected.split(" ")[1]);
            }
        });
        panel.add(comboCircuits);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnValider = new JButton("Supprimer");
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
                        rs.getString("ville_depart") + " -> " + rs.getString("ville_arrivee") +
                        " | Départ: " + rs.getString("date_depart") + " | Prix: " + rs.getInt("prix_personne") + "€";
                comboCircuits.addItem(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void valider() {
        if (id_circuit_selectionne == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un circuit!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer ce circuit?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = GestionBDD.getConnection();
                
                // Supprimer d'abord tous les déplacements journaliers associés au circuit
                String deleteDeplacementsQuery = "DELETE FROM deplacementjournalier WHERE circuit_id_circuit = ?";
                PreparedStatement deleteDeplacementsStmt = conn.prepareStatement(deleteDeplacementsQuery);
                deleteDeplacementsStmt.setInt(1, id_circuit_selectionne);
                deleteDeplacementsStmt.executeUpdate();
                
                // Puis supprimer le circuit
                String deleteQuery = "DELETE FROM circuit WHERE id_circuit = ?";
                PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery);
                deleteStmt.setInt(1, id_circuit_selectionne);
                int rowsAffected = deleteStmt.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Circuit supprimé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    validee = true;
                    setVisible(false);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression!", "Erreur", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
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