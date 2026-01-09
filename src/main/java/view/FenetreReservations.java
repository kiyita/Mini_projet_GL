package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.util.ArrayList;
import gestionnaire.SystemeComptes;
import gestionnaire.GestionReservations;
import model.Personne;
import model.Reservation;
import model.Client;

/**
 * Classe d'affichage pour les réservations
 */
public class FenetreReservations extends JPanel {
    private FenetrePrincipale fenetrePrincipale;
    private JTable tableReservations;
    private ArrayList<Reservation> reservations;
    private JButton btnPayer;

    /**
     *
     * @param fenetrePrincipale
     * @param co
     */
    public FenetreReservations(FenetrePrincipale fenetrePrincipale, Connection co) {
        this.fenetrePrincipale = fenetrePrincipale;
        this.reservations = new ArrayList<>();
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        creerInterface(co);
    }

    /**
     *
     * @param co
     */
    private void creerInterface(Connection co) {
        // Titre
        JLabel titre = new JLabel("MES RÉSERVATIONS");
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setHorizontalAlignment(JLabel.CENTER);
        add(titre, BorderLayout.NORTH);
        
        // Tableau
        String[] colonnes = {"ID", "Circuit", "Date Réservation", "Statut", "Prix/Personne"};
        DefaultTableModel modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableReservations = new JTable(modele);
        tableReservations.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Ajouter un listener pour la sélection
        tableReservations.getSelectionModel().addListSelectionListener(e -> mettreAJourBoutonPayer());
        
        JScrollPane scrollPane = new JScrollPane(tableReservations);
        add(scrollPane, BorderLayout.CENTER);
        
        // Panel de boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBoutons.setBackground(new Color(240, 248, 255));
        
        JButton btnActualiser = new JButton("Actualiser");
        btnPayer = new JButton("Payer acompte");
        btnPayer.setEnabled(false);  // Désactiver au départ
        JButton btnAnnuler = new JButton("Annuler réservation");
        JButton btnRetour = new JButton("Retour");
        
        btnActualiser.addActionListener(e -> chargerReservations(co));
        btnPayer.addActionListener(e -> payerAcompte(fenetrePrincipale.getUtilisateur(),co));
        btnAnnuler.addActionListener(e -> annulerReservation(fenetrePrincipale.getUtilisateur(),co));
        btnRetour.addActionListener(e -> fenetrePrincipale.afficherPanel("ACCUEIL"));
        
        panelBoutons.add(btnActualiser);
        panelBoutons.add(btnPayer);
        panelBoutons.add(btnAnnuler);
        panelBoutons.add(btnRetour);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    /**
     *
     * @param co
     */
    public void chargerReservations(Connection co) {
        if (fenetrePrincipale.getUtilisateur() instanceof Client) {
            Client client = (Client) fenetrePrincipale.getUtilisateur();
            // Appeler la méthode métier de SystemeComptes
            reservations = SystemeComptes.afficherReservationsGUI(client.getId_client(),co);
            afficherReservations();
        }
    }

    /**
     *
     */
    private void afficherReservations() {
        DefaultTableModel modele = (DefaultTableModel) tableReservations.getModel();
        modele.setRowCount(0);
        
        if (reservations != null && !reservations.isEmpty()) {
            for (Reservation r : reservations) {
                String statut = r.getStatut() ? "Payée" : "Non payée";
                Object[] ligne = {
                    r.getNum_reservation(),
                    r.getCircuit().getId_circuit(),
                    r.getDate_reservation(),
                    statut,
                    r.getCircuit().getPrix_personne() + "€"
                };
                modele.addRow(ligne);
            }
        } else {
            modele.setRowCount(0);
        }
    }

    /**
     *
     */
    private void mettreAJourBoutonPayer() {
        int selectedRow = tableReservations.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < reservations.size()) {
            Reservation reservation = reservations.get(selectedRow);
            // Activer le bouton si la réservation n'est pas complètement payée
            btnPayer.setEnabled(!reservation.getStatut());
        } else {
            btnPayer.setEnabled(false);
        }
    }

    /**
     *
     * @param p
     * @param co
     */
    private void payerAcompte(Personne p, Connection co) {
        int selectedRow = tableReservations.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une réservation", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Reservation reservation = reservations.get(selectedRow);
        
        // Vérifier si la réservation est déjà complètement payée
        if (reservation.getStatut()) {
            JOptionPane.showMessageDialog(this, "Cette réservation est déjà complètement payée !", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Appeler la méthode de paiement du reste
        boolean succes = GestionReservations.paiement_restantGUI(reservation.getNum_reservation(), p, co);
        
        if (succes) {
            chargerReservations(co);
        }
    }

    /**
     *
     * @param p
     * @param co
     */
    private void annulerReservation(Personne p, Connection co) {
        int selectedRow = tableReservations.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une réservation à annuler", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Reservation reservation = reservations.get(selectedRow);
        
        // Appeler la méthode d'annulation du gestionnaire
        boolean succes = GestionReservations.annuler_reservationGUI(reservation.getNum_reservation(), p, co);
        
        if (succes) {
            chargerReservations(co);
        }
    }
}
