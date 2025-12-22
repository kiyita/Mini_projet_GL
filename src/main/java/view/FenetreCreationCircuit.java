package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import gestionnaire.GestionBDD;
import model.DeplacementJournalier;
import model.Ville;
import model.Hotel;

public class FenetreCreationCircuit extends JDialog {
    private JTextField champNbPlaces;
    private JTextField champPrixPersonne;
    private JTextField champDateDepart;
    private JTextField champNbJournees;
    private ArrayList<DeplacementJournalier> liste_deplacements;
    private boolean validee = false;

    public FenetreCreationCircuit(JFrame parent) {
        super(parent, "Création d'un circuit", true);
        this.liste_deplacements = new ArrayList<>();
        setSize(500, 400);
        setLocationRelativeTo(parent);
        creerInterface();
    }

    private void creerInterface() {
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

        btnValider.addActionListener(e -> valider());
        btnAnnuler.addActionListener(e -> annuler());

        panelBoutons.add(btnValider);
        panelBoutons.add(btnAnnuler);

        add(panel, BorderLayout.CENTER);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    private void valider() {
        if (champNbPlaces.getText().isEmpty() || champPrixPersonne.getText().isEmpty() ||
                champDateDepart.getText().isEmpty() || champNbJournees.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int nb_places = Integer.parseInt(champNbPlaces.getText());
            double prix_personne = Double.parseDouble(champPrixPersonne.getText());
            LocalDate date_actuelle = LocalDate.parse(champDateDepart.getText());
            int nb_journees = Integer.parseInt(champNbJournees.getText());

            liste_deplacements.clear();
            for (int i = 1; i <= nb_journees; i++) {
                FenetreCreationJournee dialogJournee = new FenetreCreationJournee(this, i, date_actuelle);
                if (dialogJournee.estValidee()) {
                    liste_deplacements.add(dialogJournee.getDeplacementCreee());
                    date_actuelle = date_actuelle.plusDays(1);
                } else {
                    JOptionPane.showMessageDialog(this, "Création du circuit annulée", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            }

            // Sauvegarder dans la base de données (exact comme creation_circuit() console)
            sauvegarderCircuit(nb_places, prix_personne);
            
            JOptionPane.showMessageDialog(this, "Circuit créé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            validee = true;
            setVisible(false);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format invalide!", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sauvegarderCircuit(int nb_places, double prix_personne) {
        try {
            Connection conn = GestionBDD.getConnection();

            // Villes départ et arrivée (EXACT comme dans creation_circuit() console)
            String ville_depart_circuit = liste_deplacements.get(0).getVille_depart().getNom();
            String ville_arrivee_circuit = liste_deplacements.get(liste_deplacements.size() - 1).getVille_arrivee().getNom();

            // Dates départ et arrivée (EXACT comme dans creation_circuit() console)
            LocalDateTime date_depart_circuit = liste_deplacements.get(0).getDate_depart();
            LocalDateTime date_arrivee_circuit = liste_deplacements.get(liste_deplacements.size() - 1).getDate_arrivee();

            // Insertion du circuit (EXACT comme dans creation_circuit() console)
            String circuitQuery = "INSERT INTO circuit (ville_depart, ville_arrivee, nb_place, date_depart, date_arrivee, prix_personne) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement circuitStmt = conn.prepareStatement(circuitQuery, PreparedStatement.RETURN_GENERATED_KEYS);
            circuitStmt.setString(1, ville_depart_circuit);
            circuitStmt.setString(2, ville_arrivee_circuit);
            circuitStmt.setInt(3, nb_places);
            circuitStmt.setObject(4, date_depart_circuit);
            circuitStmt.setObject(5, date_arrivee_circuit);
            circuitStmt.setDouble(6, prix_personne);
            circuitStmt.executeUpdate();

            // Récupérer l'ID du circuit créé (EXACT comme dans creation_circuit() console)
            ResultSet generatedKeys = circuitStmt.getGeneratedKeys();
            int id_circuit = 0;
            if (generatedKeys.next()) {
                id_circuit = generatedKeys.getInt(1);
            }

            // Insertion des déplacements journaliers (EXACT comme dans creation_circuit() console)
            String displaceQuery = "INSERT INTO deplacementjournalier (num_journee, heure_depart, ville_depart, heure_arrivee, ville_arrivee, circuit_id_circuit) VALUES (?, ?, ?, ?, ?, ?)";
            for (DeplacementJournalier deplacement : liste_deplacements) {
                PreparedStatement displaceStmt = conn.prepareStatement(displaceQuery);
                displaceStmt.setInt(1, deplacement.getNum_journee());
                displaceStmt.setObject(2, deplacement.getDate_depart());
                displaceStmt.setString(3, deplacement.getVille_depart().getNom());
                displaceStmt.setObject(4, deplacement.getDate_arrivee());
                displaceStmt.setString(5, deplacement.getVille_arrivee().getNom());
                displaceStmt.setInt(6, id_circuit);
                displaceStmt.executeUpdate();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la création du circuit: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void annuler() {
        validee = false;
        setVisible(false);
    }

    public ArrayList<DeplacementJournalier> getDeplacements() {
        return liste_deplacements;
    }

    public boolean estValidee() {
        return validee;
    }
}