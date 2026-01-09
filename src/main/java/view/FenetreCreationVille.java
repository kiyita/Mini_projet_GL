package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

import gestionnaire.GestionCircuits;
import model.Ville;

/**
 * Classe d'affichage pour les créations
 */
public class FenetreCreationVille extends JDialog {
    private JTextField champNom;
    private JTextField champPays;
    private JTextField champNomHotel;
    private JTextField champNbEtoiles;
    private Ville villeCreee = null;
    private boolean validee = false;

    /**
     *
     * @param parent
     * @param co
     */
    public FenetreCreationVille(JDialog parent, Connection co) {
        super(parent, "Création d'une ville", true);
        setSize(450, 300);
        setLocationRelativeTo(parent);
        creerInterface(co);
    }

    /**
     *
     * @param co
     */
    private void creerInterface(Connection co) {
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        champNom = new JTextField();
        champPays = new JTextField();
        champNomHotel = new JTextField();
        champNbEtoiles = new JTextField();
        
        panelForm.add(new JLabel("Nom de la ville :"));
        panelForm.add(champNom);
        panelForm.add(new JLabel("Pays :"));
        panelForm.add(champPays);
        panelForm.add(new JLabel("Nom de l'hôtel :"));
        panelForm.add(champNomHotel);
        panelForm.add(new JLabel("Nombre d'étoiles :"));
        panelForm.add(champNbEtoiles);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnValider = new JButton("Valider");
        JButton btnAnnuler = new JButton("Annuler");

        btnValider.addActionListener(e -> valider(co));
        btnAnnuler.addActionListener(e -> annuler());

        panelBoutons.add(btnValider);
        panelBoutons.add(btnAnnuler);

        add(panelForm, BorderLayout.CENTER);
        add(panelBoutons, BorderLayout.SOUTH);
        setVisible(true);
    }

    /**
     *
     * @param co
     */
    private void valider(Connection co) {
        if (champNom.getText().isEmpty() || champPays.getText().isEmpty() || 
            champNomHotel.getText().isEmpty() || champNbEtoiles.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String nom_ville = champNom.getText().trim();
            String pays = champPays.getText().trim();
            String nom_hotel = champNomHotel.getText().trim();
            int etoiles = Integer.parseInt(champNbEtoiles.getText().trim());

            // Appeler la méthode métier de GestionCircuits
            villeCreee = GestionCircuits.creation_villeGUI(nom_ville, pays, nom_hotel, etoiles, co, this);
            
            if (villeCreee != null) {
                validee = true;
                JOptionPane.showMessageDialog(this, "Ville et hôtel créés avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                setVisible(false);
            } else {
                JOptionPane.showMessageDialog(this, "Erreur lors de la création de la ville/hôtel!", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Le nombre d'étoiles doit être un nombre entier!", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     *
     */
    private void annuler() {
        validee = false;
        villeCreee = null;
        setVisible(false);
    }

    /**
     *
     * @return
     */
    public Ville getVilleCreee() {
        return villeCreee;
    }

    /**
     *
     * @param nom
     */
    public void setNomVille(String nom) {
        champNom.setText(nom);
    }

    /**
     *
     * @return
     */
    public boolean estValidee() {
        return validee;
    }
}