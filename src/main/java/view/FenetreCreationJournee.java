package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import gestionnaire.GestionCircuits;
import model.DeplacementJournalier;
import model.Ville;

/**
 *
 */
public class FenetreCreationJournee extends JDialog {
    private JTextField champVilleDepart;
    private JTextField champHeureDepart;
    private JTextField champVilleArrivee;
    private JTextField champHeureArrivee;
    private DeplacementJournalier deplacement;
    private boolean validee = false;
    private int num_journee;
    private LocalDate date_journee;

    /**
     *
     * @param parent
     * @param num_journee
     * @param date_journee
     * @param co
     */
    public FenetreCreationJournee(JDialog parent, int num_journee, LocalDate date_journee, Connection co) {
        super(parent, "Création Journée " + num_journee, true);
        this.num_journee = num_journee;
        this.date_journee = date_journee;
        setSize(450, 300);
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

        champVilleDepart = new JTextField();
        champHeureDepart = new JTextField();
        champVilleArrivee = new JTextField();
        champHeureArrivee = new JTextField();

        panel.add(new JLabel("Ville de départ :"));
        panel.add(champVilleDepart);
        panel.add(new JLabel("Heure de départ (HH:MM) :"));
        panel.add(champHeureDepart);
        panel.add(new JLabel("Ville d'arrivée :"));
        panel.add(champVilleArrivee);
        panel.add(new JLabel("Heure d'arrivée (HH:MM) :"));
        panel.add(champHeureArrivee);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        JButton btnValider = new JButton("Valider");
        JButton btnAnnuler = new JButton("Annuler");

        btnValider.addActionListener(e -> valider(co));
        btnAnnuler.addActionListener(e -> annuler());

        panelBoutons.add(btnValider);
        panelBoutons.add(btnAnnuler);

        add(panel, BorderLayout.CENTER);
        add(panelBoutons, BorderLayout.SOUTH);
        setVisible(true);
    }

    /**
     *
     * @param co
     */
    private void valider(Connection co) {
        if (champVilleDepart.getText().isEmpty() || champHeureDepart.getText().isEmpty() ||
                champVilleArrivee.getText().isEmpty() || champHeureArrivee.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String ville_depart_str = champVilleDepart.getText().trim();
            String ville_arrivee_str = champVilleArrivee.getText().trim();
            
            // Vérifier et charger/créer ville de départ (EXACT comme dans creation_journee())
            Ville ville_depart_type = verifierEtChargerVille(ville_depart_str, co);
            if (ville_depart_type == null) {
                return; // Annulation lors de la création de ville
            }
            
            // Vérifier et charger/créer ville d'arrivée (EXACT comme dans creation_journee())
            Ville ville_arrivee_type = verifierEtChargerVille(ville_arrivee_str, co);
            if (ville_arrivee_type == null) {
                return; // Annulation lors de la création de ville
            }
            
            // Parser les heures
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
            LocalTime timeDepart = LocalTime.parse(champHeureDepart.getText(), timeFormatter);
            LocalTime timeArrivee = LocalTime.parse(champHeureArrivee.getText(), timeFormatter);
            LocalDateTime dateTimeDepart = LocalDateTime.of(date_journee, timeDepart);
            LocalDateTime dateTimeArrivee = LocalDateTime.of(date_journee, timeArrivee);

            // Créer le déplacement
            deplacement = new DeplacementJournalier(num_journee, num_journee, dateTimeDepart, dateTimeArrivee,
                    ville_depart_type, ville_arrivee_type);
            validee = true;
            setVisible(false);
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format d'heure invalide! Utilisez le format H:mm (ex: 14:30)", "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     *
     * @param nomVille
     * @param co
     * @return
     */
    private Ville verifierEtChargerVille(String nomVille, Connection co) {
        // Appeler la méthode métier de GestionCircuits
        Ville ville = GestionCircuits.verifierEtChargerVilleGUI(nomVille, co, this);
        
        if (ville == null) {
            // La ville n'existe pas, proposer la création
            int choix = JOptionPane.showConfirmDialog(this, 
                "La ville '" + nomVille + "' n'existe pas.\nVoulez-vous la créer?",
                "Ville non trouvée", JOptionPane.YES_NO_OPTION);
            
            if (choix == JOptionPane.YES_OPTION) {
                // créer ville via un dialog
                FenetreCreationVille dialogVille = new FenetreCreationVille(this, co);
                // pré-remplir  nom ville
                dialogVille.setNomVille(nomVille);
                return dialogVille.getVilleCreee();
            } else {
                return null; // annulation
            }
        } else {
            return ville;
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
    public DeplacementJournalier getDeplacementCreee() {
        return deplacement;
    }

    /**
     *
     * @return
     */
    public boolean estValidee() {
        return validee;
    }
}