package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import gestionnaire.GestionBDD;
import model.Ville;
import model.Hotel;

public class FenetreCreationVille extends JDialog {
    private JTextField champNom;
    private JTextField champPays;
    private JTextField champNomHotel;
    private JTextField champNbEtoiles;
    private Ville villeCreee = null;
    private boolean validee = false;

    public FenetreCreationVille(JDialog parent) {
        super(parent, "Création d'une ville", true);
        setSize(450, 300);
        setLocationRelativeTo(parent);
        creerInterface();
    }

    private void creerInterface() {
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

        btnValider.addActionListener(e -> valider());
        btnAnnuler.addActionListener(e -> annuler());

        panelBoutons.add(btnValider);
        panelBoutons.add(btnAnnuler);

        add(panelForm, BorderLayout.CENTER);
        add(panelBoutons, BorderLayout.SOUTH);
        setVisible(true);
    }

    private void valider() {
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

            Connection conn = GestionBDD.getConnection();
            
            // Créer l'hôtel en base de données EN PREMIER (EXACT comme dans FenetreCreationHotel)
            String queryHotel = "INSERT INTO hotel (nom_ville, nom_hotel, nb_etoiles) VALUES (?, ?, ?)";
            PreparedStatement stmtHotel = conn.prepareStatement(queryHotel, PreparedStatement.RETURN_GENERATED_KEYS);
            stmtHotel.setString(1, nom_ville);
            stmtHotel.setString(2, nom_hotel);
            stmtHotel.setInt(3, etoiles);
            stmtHotel.executeUpdate();

            // Créer la ville en base de données APRÈS l'hôtel (clé étrangère)
            String queryVille = "INSERT INTO ville (nom, pays, hotel_nom_ville) VALUES (?, ?, ?)";
            PreparedStatement stmtVille = conn.prepareStatement(queryVille);
            stmtVille.setString(1, nom_ville);
            stmtVille.setString(2, pays);
            stmtVille.setString(3, nom_ville);  // Doit être le nom_ville (clé étrangère vers hotel.nom_ville)
            stmtVille.executeUpdate();

            // Créer l'objet Ville
            Hotel hotel = new Hotel(nom_ville, nom_hotel, etoiles);
            villeCreee = new Ville(pays, hotel, nom_ville);
            validee = true;
            JOptionPane.showMessageDialog(this, "Ville et hôtel créés avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            setVisible(false);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Le nombre d'étoiles doit être un nombre entier!", "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la création de la ville/hôtel: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void annuler() {
        validee = false;
        villeCreee = null;
        setVisible(false);
    }

    public Ville getVilleCreee() {
        return villeCreee;
    }

    public void setNomVille(String nom) {
        champNom.setText(nom);
    }

    public boolean estValidee() {
        return validee;
    }
}