package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.util.ArrayList;
import gestionnaire.GestionCircuits;
import model.Circuit;

/**
 * Classe d'affichage pour la suppression des circuits
 */
public class FenetreSuppressionCircuit extends JDialog {
    private JComboBox<String> comboCircuits;
    private int id_circuit_selectionne = -1;
    private boolean validee = false;

    /**
     *
     * @param parent
     * @param co
     */
    public FenetreSuppressionCircuit(JFrame parent, Connection co) {
        super(parent, "Suppression d'un circuit", true);
        setSize(450, 250);
        setLocationRelativeTo(parent);
        creerInterface(co);
    }

    /**
     *
     * @param co
     */
    private void creerInterface(Connection co) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Sélectionnez le circuit à supprimer :"));

        comboCircuits = new JComboBox<>();
        chargerCircuits(co);
        comboCircuits.addActionListener(e -> {
            String selected = (String) comboCircuits.getSelectedItem();
            if (selected != null) {
                try {
                    id_circuit_selectionne = Integer.parseInt(selected.split(" ")[1]);
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException ex) {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la sélection du circuit: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        panel.add(comboCircuits);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnValider = new JButton("Supprimer");
        JButton btnAnnuler = new JButton("Annuler");

        btnValider.addActionListener(e -> valider(co));
        btnAnnuler.addActionListener(e -> annuler());

        panelBoutons.add(btnValider);
        panelBoutons.add(btnAnnuler);

        add(panel, BorderLayout.CENTER);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    /**
     *
     * @param co
     */
    private void chargerCircuits(Connection co) {
        try {
            ArrayList<Circuit> circuits = GestionCircuits.obtenirTousLesCircuitsGUI(co);
            for (Circuit circuit : circuits) {
                String item = "ID: " + circuit.getId_circuit() + " | " +
                        circuit.getVille_depart().getNom() + " -> " + circuit.getVille_arrivee().getNom() +
                        " | Départ: " + circuit.getDate_depart() + " | Prix: " + circuit.getPrix_personne() + "€";
                comboCircuits.addItem(item);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des circuits: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     *
     * @param co
     */
    private void valider(Connection co) {
        if (id_circuit_selectionne == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un circuit!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer ce circuit?", "Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                // Appeler la méthode métier de GestionCircuits
                if (GestionCircuits.suppression_circuitGUI(id_circuit_selectionne, co, this)) {
                    JOptionPane.showMessageDialog(this, "Circuit supprimé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    validee = true;
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression!", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     *
     */
    private void annuler() {
        validee = false;
        setVisible(false);
    }

    /**
     *
     * @return
     */
    public boolean estValidee() {
        return validee;
    }
}