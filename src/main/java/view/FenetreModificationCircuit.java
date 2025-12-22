package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import gestionnaire.GestionBDD;
import model.DeplacementJournalier;

public class FenetreModificationCircuit extends JDialog {
    private JComboBox<String> comboCircuits;
    private JComboBox<String> comboJournees;
    private int id_circuit_selectionne = -1;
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
            String query = "SELECT num_journee FROM deplacementjournalier WHERE circuit_id_circuit = ? ORDER BY num_journee";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id_circuit_selectionne);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                comboJournees.addItem("Journée " + rs.getInt("num_journee"));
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

        int num_journee = comboJournees.getSelectedIndex() + 1;
        validee = true;
        setVisible(false);
    }

    private void annuler() {
        validee = false;
        setVisible(false);
    }

    public int getIdCircuit() {
        return id_circuit_selectionne;
    }

    public int getNumJournee() {
        return comboJournees.getSelectedIndex() + 1;
    }

    public boolean estValidee() {
        return validee;
    }
}