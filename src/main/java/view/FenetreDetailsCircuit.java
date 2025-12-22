package view;

import javax.swing.*;
import java.awt.*;
import gestionnaire.GestionCircuits;
import model.Circuit;
import model.DeplacementJournalier;

public class FenetreDetailsCircuit extends JPanel {
    private FenetrePrincipale fenetrePrincipale;
    private Circuit circuit;
    private JTextArea areaDetails;
    private JList<String> listDeplacements;

    public FenetreDetailsCircuit(FenetrePrincipale fenetrePrincipale, int id_circuit) {
        this.fenetrePrincipale = fenetrePrincipale;
        this.circuit = GestionCircuits.obtenirDetailsCircuit(id_circuit);
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        creerInterface();
    }
    
    private void creerInterface() {
        // Titre
        JLabel titre = new JLabel("DÉTAILS DU CIRCUIT #" + circuit.getId_circuit());
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setHorizontalAlignment(JLabel.CENTER);
        add(titre, BorderLayout.NORTH);

        // Panel principal avec deux parties
        JPanel panelCenter = new JPanel(new GridLayout(1, 2, 10, 10));
        panelCenter.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Partie gauche : Détails du circuit
        areaDetails = new JTextArea();
        areaDetails.setEditable(false);
        areaDetails.setFont(new Font("Arial", Font.PLAIN, 12));
        areaDetails.setText(afficherDetailsCircuit());
        JScrollPane scrollDetails = new JScrollPane(areaDetails);
        panelCenter.add(scrollDetails);

        // Partie droite : Liste des déplacements
        String[] deplacements = new String[circuit.getSuite_deplacements().size()];
        for (int i = 0; i < circuit.getSuite_deplacements().size(); i++) {
            DeplacementJournalier dj = circuit.getSuite_deplacements().get(i);
            deplacements[i] = "Jour " + dj.getNum_journee() + ": " + dj.getVille_depart().getNom() + " → " + dj.getVille_arrivee().getNom();
        }
        listDeplacements = new JList<>(deplacements);
        listDeplacements.setFont(new Font("Arial", Font.PLAIN, 12));
        listDeplacements.addListSelectionListener(e -> afficherDetailsJournee());
        JScrollPane scrollDeplacements = new JScrollPane(listDeplacements);
        panelCenter.add(scrollDeplacements);

        add(panelCenter, BorderLayout.CENTER);

        // Boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBoutons.setBackground(new Color(240, 248, 255));

        JButton btnReserver = new JButton("Réserver ce circuit");
        JButton btnRetour = new JButton("Retour");

        btnReserver.addActionListener(e -> JOptionPane.showMessageDialog(this, "Réservation non implémentée", "Info", JOptionPane.INFORMATION_MESSAGE));
        btnRetour.addActionListener(e -> fenetrePrincipale.afficherPanel("CIRCUITS"));

        panelBoutons.add(btnReserver);
        panelBoutons.add(btnRetour);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    private String afficherDetailsCircuit() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DÉTAILS DU CIRCUIT ===\n\n");
        sb.append("ID Circuit: ").append(circuit.getId_circuit()).append("\n");
        sb.append("Départ: ").append(circuit.getVille_depart().getNom())
            .append(" (").append(circuit.getVille_depart().getPays()).append(")\n");
        sb.append("Arrivée: ").append(circuit.getVille_arrivee().getNom())
            .append(" (").append(circuit.getVille_arrivee().getPays()).append(")\n\n");
        sb.append("Date départ: ").append(circuit.getDate_depart()).append("\n");
        sb.append("Date arrivée: ").append(circuit.getDate_arrivee()).append("\n\n");
        sb.append("Places disponibles: ").append(circuit.getNb_place()).append("\n");
        sb.append("Prix par personne: ").append(circuit.getPrix_personne()).append("€\n\n");
        sb.append("Nombre de journées: ").append(circuit.getSuite_deplacements().size()).append("\n");
        return sb.toString();
    }

    private void afficherDetailsJournee() {
        int index = listDeplacements.getSelectedIndex();
        if (index >= 0) {
            DeplacementJournalier dj = circuit.getSuite_deplacements().get(index);
            StringBuilder sb = new StringBuilder();
            sb.append("=== JOURNÉE ").append(dj.getNum_journee()).append(" ===\n\n");
            sb.append("Départ: ").append(dj.getVille_depart().getNom()).append("\n");
            sb.append("Heure départ: ").append(dj.getDate_depart()).append("\n\n");
            sb.append("Arrivée: ").append(dj.getVille_arrivee().getNom()).append("\n");
            sb.append("Heure arrivée: ").append(dj.getDate_arrivee()).append("\n");
            
            JDialog dialogDetails = new JDialog();
            dialogDetails.setTitle("Détails Journée " + dj.getNum_journee());
            dialogDetails.setSize(400, 300);
            dialogDetails.setLocationRelativeTo(this);
            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            dialogDetails.add(new JScrollPane(textArea));
            dialogDetails.setVisible(true);
        }
    }
}