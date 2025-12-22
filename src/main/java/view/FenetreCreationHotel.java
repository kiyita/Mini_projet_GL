package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import gestionnaire.GestionBDD;
import model.Hotel;

public class FenetreCreationHotel extends JDialog {
    private JTextField champNomHotel;
    private JTextField champNbEtoiles;
    private Hotel hotelCreee = null;
    private boolean validee = false;
    private String nomVille;

    public FenetreCreationHotel(JDialog parent, String nomVille) {
        super(parent, "Création d'un hôtel", true);
        this.nomVille = nomVille;
        setSize(400, 250);
        setLocationRelativeTo(parent);
        creerInterface();
    }

    private void creerInterface() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        champNomHotel = new JTextField();
        champNbEtoiles = new JTextField();

        panel.add(new JLabel("Nom de l'hôtel :"));
        panel.add(champNomHotel);
        panel.add(new JLabel("Nombre d'étoiles :"));
        panel.add(champNbEtoiles);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnValider = new JButton("Valider");
        JButton btnAnnuler = new JButton("Annuler");

        btnValider.addActionListener(e -> valider());
        btnAnnuler.addActionListener(e -> annuler());

        panelBoutons.add(btnValider);
        panelBoutons.add(btnAnnuler);

        add(panel, BorderLayout.CENTER);
        add(panelBoutons, BorderLayout.SOUTH);
        setVisible(true);
    }

    private void valider() {
        if (champNomHotel.getText().isEmpty() || champNbEtoiles.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String nom_hotel = champNomHotel.getText().trim();
            int etoiles = Integer.parseInt(champNbEtoiles.getText().trim());

            // Créer l'hôtel en base de données (EXACT comme dans creation_hotel())
            Connection conn = GestionBDD.getConnection();
            String query = "INSERT INTO hotel (nom_ville, nom_hotel, nb_etoiles) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS);
            stmt.setString(1, nomVille);
            stmt.setString(2, nom_hotel);
            stmt.setInt(3, etoiles);
            stmt.executeUpdate();

            // Créer l'objet Hotel
            hotelCreee = new Hotel(nomVille, nom_hotel, etoiles);
            validee = true;
            JOptionPane.showMessageDialog(this, "Hôtel créé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            setVisible(false);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Le nombre d'étoiles doit être un nombre entier!", "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la création de l'hôtel: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void annuler() {
        validee = false;
        hotelCreee = null;
        setVisible(false);
    }

    public Hotel getHotelCreee() {
        return hotelCreee;
    }

    public boolean estValidee() {
        return validee;
    }
}