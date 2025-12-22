package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import gestionnaire.GestionBDD;
import model.Ville;
import model.Hotel;

public class FenetreCreationVille extends JDialog {
    private JTextField champNom;
    private JTextField champPays;
    private JComboBox<String> comboHotel;
    private JButton btnCreerHotel;
    private Ville villeCreee = null;
    private boolean validee = false;
    private String hotelSelectionne = null;

    public FenetreCreationVille(JDialog parent) {
        super(parent, "Création d'une ville", true);
        setSize(450, 300);
        setLocationRelativeTo(parent);
        creerInterface();
    }

    private void creerInterface() {
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        champNom = new JTextField();
        champPays = new JTextField();
        comboHotel = new JComboBox<>();
        
        panelForm.add(new JLabel("Nom de la ville :"));
        panelForm.add(champNom);
        panelForm.add(new JLabel("Pays :"));
        panelForm.add(champPays);
        panelForm.add(new JLabel("Hôtel :"));
        
        // Panel pour les hôtels
        JPanel panelHotel = new JPanel(new BorderLayout(5, 0));
        comboHotel.setEditable(false);
        btnCreerHotel = new JButton("Créer nouvel hôtel");
        btnCreerHotel.addActionListener(e -> creerNouvelHotel());
        panelHotel.add(comboHotel, BorderLayout.CENTER);
        panelHotel.add(btnCreerHotel, BorderLayout.EAST);
        
        panelForm.add(panelHotel);

        // Charger les hôtels existants
        chargerHotels();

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

    private void chargerHotels() {
        try {
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT DISTINCT nom_hotel FROM hotel ORDER BY nom_hotel";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            comboHotel.removeAllItems();
            while (rs.next()) {
                comboHotel.addItem(rs.getString("nom_hotel"));
            }

            if (comboHotel.getItemCount() == 0) {
                comboHotel.addItem("Aucun hôtel existant");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des hôtels: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void creerNouvelHotel() {
        if (champNom.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez d'abord entrer le nom de la ville!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        FenetreCreationHotel dialogHotel = new FenetreCreationHotel(this, champNom.getText());
        if (dialogHotel.estValidee()) {
            Hotel hotelCreee = dialogHotel.getHotelCreee();
            if (hotelCreee != null) {
                // Ajouter le nouvel hôtel à la comboBox
                comboHotel.addItem(hotelCreee.getNomVille());
                comboHotel.setSelectedItem(hotelCreee.getNomVille());
                hotelSelectionne = hotelCreee.getNomVille();
            }
        }
    }

    private void valider() {
        if (champNom.getText().isEmpty() || champPays.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir le nom de la ville et le pays!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (comboHotel.getSelectedItem() == null || comboHotel.getSelectedItem().toString().equals("Aucun hôtel existant")) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner ou créer un hôtel!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String nom_ville = champNom.getText().trim();
            String pays = champPays.getText().trim();
            String hotel_nom = comboHotel.getSelectedItem().toString();

            // Créer la ville en base de données (EXACT comme dans creation_ville())
            Connection conn = GestionBDD.getConnection();
            String query = "INSERT INTO ville (nom, pays, hotel_nom_ville) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, nom_ville);
            stmt.setString(2, pays);
            stmt.setString(3, hotel_nom);
            stmt.executeUpdate();

            // Créer l'objet Ville
            villeCreee = new Ville(pays, new Hotel(hotel_nom), nom_ville);
            validee = true;
            JOptionPane.showMessageDialog(this, "Ville créée avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            setVisible(false);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la création de la ville: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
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