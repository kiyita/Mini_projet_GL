package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

import gestionnaire.GestionReservations;
import model.Circuit;
import model.Personne;

/**
 * Classe d'affichage pour les réservations des circuits
 */
public class FenetreReservationCircuit extends JDialog {
    private Personne utilisateur;
    private Circuit circuit;
    private JLabel labelCircuit;
    private JLabel labelPlacesDisponibles;
    private JLabel labelPrix;

    /**
     *
     * @param parent
     * @param utilisateur
     * @param circuit
     * @param co
     */
    public FenetreReservationCircuit(JFrame parent, Personne utilisateur, Circuit circuit, Connection co) {
        super(parent, "Réserver un circuit", true);
        this.utilisateur = utilisateur;
        this.circuit = circuit;
        setSize(500, 300);
        setLocationRelativeTo(parent);
        creerInterface(co);
    }

    /**
     *
     * @param co
     */
    private void creerInterface(Connection co) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panneau d'informations sur le circuit
        JPanel panelInfo = new JPanel(new GridLayout(4, 1, 10, 10));
        panelInfo.setBorder(BorderFactory.createTitledBorder("Détails du circuit"));

        labelCircuit = new JLabel("Circuit : " + circuit.getVille_depart().getNom() + " → " + circuit.getVille_arrivee().getNom());
        labelCircuit.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel labelDates = new JLabel("Dates : " + circuit.getDate_depart() + " à " + circuit.getDate_arrivee());
        labelDates.setFont(new Font("Arial", Font.PLAIN, 12));

        labelPlacesDisponibles = new JLabel("Places disponibles : " + circuit.getNb_place());
        labelPlacesDisponibles.setFont(new Font("Arial", Font.PLAIN, 12));

        labelPrix = new JLabel("Prix par personne : " + circuit.getPrix_personne() + "€");
        labelPrix.setFont(new Font("Arial", Font.PLAIN, 12));

        panelInfo.add(labelCircuit);
        panelInfo.add(labelDates);
        panelInfo.add(labelPlacesDisponibles);
        panelInfo.add(labelPrix);

        panel.add(panelInfo, BorderLayout.NORTH);

        // Panneau des boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnConfirmerReservation = new JButton("Confirmer la réservation");
        JButton btnAnnuler = new JButton("Annuler");

        btnConfirmerReservation.addActionListener(e -> confirmerReservation(co));
        btnAnnuler.addActionListener(e -> dispose());

        panelBoutons.add(btnConfirmerReservation);
        panelBoutons.add(btnAnnuler);

        panel.add(panelBoutons, BorderLayout.SOUTH);

        add(panel);
    }

    /**
     *
     * @param co
     */
    private void confirmerReservation(Connection co) {
        try {
            // Appeler la méthode GUI de GestionReservations
            boolean succes = GestionReservations.procedure_reservationGUI(utilisateur, circuit.getId_circuit(), co);
            
            if (succes) {
                dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la réservation: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
