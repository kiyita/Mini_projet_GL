package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import gestionnaire.GestionCircuits;
import model.DeplacementJournalier;

/**
 * Classe d'affichage pour la création des circuits
 */
public class FenetreCreationCircuit extends JDialog {
    private JTextField champNbPlaces;
    private JTextField champPrixPersonne;
    private JTextField champDateDepart;
    private JTextField champNbJournees;
    private ArrayList<DeplacementJournalier> liste_deplacements;
    private boolean validee = false;

    /**
     *
     * @param parent
     * @param co
     */
    public FenetreCreationCircuit(JFrame parent, Connection co) {
        super(parent, "Création d'un circuit", true);
        this.liste_deplacements = new ArrayList<>();
        setSize(500, 400);
        setLocationRelativeTo(parent);
        creerInterface(co);
    }

    /**
     *
     * @param co
     */
    private void creerInterface(Connection co) {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        champNbPlaces = new JTextField();
        champPrixPersonne = new JTextField();
        champDateDepart = new JTextField();
        champNbJournees = new JTextField();

        panel.add(new JLabel("Nombre de places :"));
        panel.add(champNbPlaces);
        panel.add(new JLabel("Prix par personne :"));
        panel.add(champPrixPersonne);
        panel.add(new JLabel("Date de départ (yyyy-MM-dd) :"));
        panel.add(champDateDepart);
        panel.add(new JLabel("Nombre de journées :"));
        panel.add(champNbJournees);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnValider = new JButton("Valider");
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
    private void valider(Connection co) {
        if (champNbPlaces.getText().isEmpty() || champPrixPersonne.getText().isEmpty() ||
                champDateDepart.getText().isEmpty() || champNbJournees.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int nb_places = Integer.parseInt(champNbPlaces.getText());
            int prix_personne = Integer.parseInt(champPrixPersonne.getText());
            LocalDate date_actuelle = LocalDate.parse(champDateDepart.getText());
            int nb_journees = Integer.parseInt(champNbJournees.getText());

            liste_deplacements.clear();
            for (int i = 1; i <= nb_journees; i++) {
                FenetreCreationJournee dialogJournee = new FenetreCreationJournee(this, i, date_actuelle, co);
                if (dialogJournee.estValidee()) {
                    liste_deplacements.add(dialogJournee.getDeplacementCreee());
                    date_actuelle = date_actuelle.plusDays(1);
                } else {
                    JOptionPane.showMessageDialog(this, "Création du circuit annulée", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            }

            // Appeler la méthode métier de GestionCircuits
            if (GestionCircuits.creation_circuitGUI(nb_places, prix_personne, liste_deplacements, co, this)) {
                JOptionPane.showMessageDialog(this, "Circuit créé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                validee = true;
                setVisible(false);
            } else {
                JOptionPane.showMessageDialog(this, "Erreur lors de la création du circuit!", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format numérique invalide: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format de date invalide! Utilisez le format yyyy-MM-dd (ex: 2025-12-15)", "Erreur", JOptionPane.ERROR_MESSAGE);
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
    public ArrayList<DeplacementJournalier> getDeplacements() {
        return liste_deplacements;
    }

    /**
     *
     * @return
     */
    public boolean estValidee() {
        return validee;
    }
}