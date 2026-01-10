package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import gestionnaire.GestionCircuits;
import model.Circuit;
import model.DeplacementJournalier;

/**
 * Classe d'affichage pour la modification des circuits
 */
public class FenetreModificationCircuit extends JDialog {
    private JComboBox<String> comboCircuits;
    private JComboBox<String> comboJournees;
    private int id_circuit_selectionne = -1;
    private boolean validee = false;

    /**
     *
     * @param parent
     * @param co
     */
    public FenetreModificationCircuit(JFrame parent, Connection co) {
        super(parent, "Modification d'un circuit", true);
        setSize(500, 300);
        setLocationRelativeTo(parent);
        creerInterface(co);
    }

    /**
     *
     * @param co
     */
    private void creerInterface(Connection co) {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Sélectionnez le circuit :"));
        comboCircuits = new JComboBox<>();
        chargerCircuits(co);
        comboCircuits.addActionListener(e -> {
            String selected = (String) comboCircuits.getSelectedItem();
            if (selected != null) {
                try {
                    id_circuit_selectionne = Integer.parseInt(selected.split(" ")[1]);
                    chargerJournees(co);
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException ex) {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la sélection du circuit: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        panel.add(comboCircuits);

        panel.add(new JLabel("Sélectionnez la journée à modifier :"));
        comboJournees = new JComboBox<>();
        panel.add(comboJournees);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnValider = new JButton("Modifier");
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
        ArrayList<Circuit> circuits = GestionCircuits.obtenirTousLesCircuitsGUI(co);
        for (Circuit circuit : circuits) {
            String item = "ID: " + circuit.getId_circuit() + " | " +
                    circuit.getVille_depart().getNom() + " -> " + circuit.getVille_arrivee().getNom();
            comboCircuits.addItem(item);
        }
    }

    /**
     *
     * @param co
     */
    private void chargerJournees(Connection co) {
        try {
            comboJournees.removeAllItems();
            ArrayList<Integer> journees = GestionCircuits.obtenirJourneesCircuitGUI(id_circuit_selectionne, co);
            for (Integer journee : journees) {
                comboJournees.addItem("Journée " + journee);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des journées: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     *
     * @param co
     */
    private void valider(Connection co) {
        if (id_circuit_selectionne == -1 || comboJournees.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un circuit et une journée!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int num_journee_selectionnee = comboJournees.getSelectedIndex() + 1;
            
            // Récupérer la date de la journée depuis la base de données
            LocalDate date_journee = GestionCircuits.obtenirDateJourneeGUI(id_circuit_selectionne, num_journee_selectionnee, co, this);
            
            // Vérifier que la journée a bien été trouvée
            if (date_journee == null) {
                return;
            }

            // Ouvrir un dialog pour modifier la journée
            FenetreCreationJournee dialogModifJournee = new FenetreCreationJournee(this, num_journee_selectionnee, date_journee, co);
            if (dialogModifJournee.estValidee()) {
                DeplacementJournalier nouveauDeplacement = dialogModifJournee.getDeplacementCreee();

                // Appeler la méthode métier de GestionCircuits
                if (GestionCircuits.modification_circuitGUI(id_circuit_selectionne, num_journee_selectionnee, nouveauDeplacement, co, this)) {
                    JOptionPane.showMessageDialog(this, "Journée modifiée avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    validee = true;
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la modification!", "Erreur", JOptionPane.ERROR_MESSAGE);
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