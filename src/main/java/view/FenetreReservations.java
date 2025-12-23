package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import gestionnaire.SystemeComptes;
import model.Reservation;
import model.Client;

public class FenetreReservations extends JPanel {
    private FenetrePrincipale fenetrePrincipale;
    private JTable tableReservations;
    private ArrayList<Reservation> reservations;

    public FenetreReservations(FenetrePrincipale fenetrePrincipale) {
        this.fenetrePrincipale = fenetrePrincipale;
        this.reservations = new ArrayList<>();
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        creerInterface();
    }
    
    private void creerInterface() {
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
        
        JScrollPane scrollPane = new JScrollPane(tableReservations);
        add(scrollPane, BorderLayout.CENTER);
        
        // Panel de boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBoutons.setBackground(new Color(240, 248, 255));
        
        JButton btnActualiser = new JButton("Actualiser");
        JButton btnPayer = new JButton("Payer acompte");
        JButton btnAnnuler = new JButton("Annuler réservation");
        JButton btnRetour = new JButton("Retour");
        
        btnActualiser.addActionListener(e -> chargerReservations());
        btnPayer.addActionListener(e -> JOptionPane.showMessageDialog(this, "Fonction paiement non implémentée", "Info", JOptionPane.INFORMATION_MESSAGE));
        btnAnnuler.addActionListener(e -> JOptionPane.showMessageDialog(this, "Fonction annulation non implémentée", "Info", JOptionPane.INFORMATION_MESSAGE));
        btnRetour.addActionListener(e -> fenetrePrincipale.afficherPanel("ACCUEIL"));
        
        panelBoutons.add(btnActualiser);
        panelBoutons.add(btnPayer);
        panelBoutons.add(btnAnnuler);
        panelBoutons.add(btnRetour);
        add(panelBoutons, BorderLayout.SOUTH);
    }
    
    public void chargerReservations() {
        if (fenetrePrincipale.getUtilisateur() instanceof Client) {
            Client client = (Client) fenetrePrincipale.getUtilisateur();
            // Appeler la méthode métier de SystemeComptes
            reservations = SystemeComptes.afficherReservationsGUI(client.getId_client());
            afficherReservations();
        }
    }
    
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
}
