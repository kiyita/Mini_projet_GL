package view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import gestionnaire.GestionCircuits;
import model.Circuit;

public class FenetreCircuit extends JPanel {
    private FenetrePrincipale fenetrePrincipale;
    private JTextField champDateDepart;
    private JTextField champDateArrivee;
    private JTextField champPaysDepart;
    private JTextField champVilleDepart;
    private JTextField champPaysArrivee;
    private JTextField champVilleArrivee;
    private JTextField champNbPersonnes;
    private JTextArea areaResultats;
    private ArrayList<Circuit> circuitsResultats;

    public FenetreCircuit(FenetrePrincipale fenetrePrincipale) {
        this.fenetrePrincipale = fenetrePrincipale;
        this.circuitsResultats = new ArrayList<>();
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));
        
        creerInterface();
    }
    
    private void creerInterface() {
        // Titre
        JLabel titre = new JLabel("RECHERCHE DE CIRCUITS");
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setHorizontalAlignment(JLabel.CENTER);
        add(titre, BorderLayout.NORTH);
        
        // Formulaire de filtres
        JPanel panelFiltres = new JPanel(new GridLayout(4, 4, 10, 10));
        panelFiltres.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        panelFiltres.setBackground(new Color(240, 248, 255));
        
        champDateDepart = new JTextField();
        champDateArrivee = new JTextField();
        champPaysDepart = new JTextField();
        champVilleDepart = new JTextField();
        champPaysArrivee = new JTextField();
        champVilleArrivee = new JTextField();
        champNbPersonnes = new JTextField();
        
        panelFiltres.add(new JLabel("Date départ (yyyy-MM-dd) :"));
        panelFiltres.add(champDateDepart);
        panelFiltres.add(new JLabel("Pays départ :"));
        panelFiltres.add(champPaysDepart);
        
        panelFiltres.add(new JLabel("Date arrivée (yyyy-MM-dd) :"));
        panelFiltres.add(champDateArrivee);
        panelFiltres.add(new JLabel("Ville départ :"));
        panelFiltres.add(champVilleDepart);
        
        panelFiltres.add(new JLabel("Pays arrivée :"));
        panelFiltres.add(champPaysArrivee);
        panelFiltres.add(new JLabel("Ville arrivée :"));
        panelFiltres.add(champVilleArrivee);
        
        panelFiltres.add(new JLabel("Nb personnes :"));
        panelFiltres.add(champNbPersonnes);
        
        JPanel panelCenter = new JPanel(new BorderLayout());
        panelCenter.add(panelFiltres, BorderLayout.NORTH);
        
        // Zone de résultats
        areaResultats = new JTextArea();
        areaResultats.setEditable(false);
        areaResultats.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(areaResultats);
        panelCenter.add(scrollPane, BorderLayout.CENTER);
        
        add(panelCenter, BorderLayout.CENTER);
        
        // Boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBoutons.setBackground(new Color(240, 248, 255));
        
        JButton btnRechercher = new JButton("Rechercher");
        JButton btnReinitialiser = new JButton("Réinitialiser");
        JButton btnRetour = new JButton("Retour");
        
        btnRechercher.addActionListener(e -> effectuerRecherche());
        btnReinitialiser.addActionListener(e -> reinitialiserFiltres());
        btnRetour.addActionListener(e -> fenetrePrincipale.afficherPanel("ACCUEIL"));
        
        panelBoutons.add(btnRechercher);
        panelBoutons.add(btnReinitialiser);
        panelBoutons.add(btnRetour);
        add(panelBoutons, BorderLayout.SOUTH);
    }
    
    private void effectuerRecherche() {
        String dateDepart = champDateDepart.getText().trim();
        String dateArrivee = champDateArrivee.getText().trim();
        String paysDepart = champPaysDepart.getText().trim();
        String villeDepart = champVilleDepart.getText().trim();
        String paysArrivee = champPaysArrivee.getText().trim();
        String villeArrivee = champVilleArrivee.getText().trim();
        String nbPersonnesStr = champNbPersonnes.getText().trim();
        
        int nbPersonnes = 0;
        if (!nbPersonnesStr.isEmpty()) {
            try {
                nbPersonnes = Integer.parseInt(nbPersonnesStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Nombre de personnes invalide!", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        try {
            circuitsResultats = GestionCircuits.filtrage_circuitsGUI(dateDepart, dateArrivee, paysDepart, villeDepart, paysArrivee, villeArrivee, nbPersonnes);
            afficherResultats();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la recherche: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void afficherResultats() {
        StringBuilder sb = new StringBuilder();
        
        if (circuitsResultats.isEmpty()) {
            sb.append("Aucun circuit trouvé avec ces critères.");
        } else {
            sb.append(String.format("%-5s | %-15s | %-15s | %-6s | %-20s | %-10s%n", 
                "ID", "Départ", "Arrivée", "Places", "Date départ", "Prix"));
            sb.append("================================================================\n");
            
            for (Circuit c : circuitsResultats) {
                sb.append(String.format("%-5s | %-15s | %-15s | %-6d | %-20s | %-10d€%n",
                    c.getId_circuit(),
                    c.getVille_depart().getNom(),
                    c.getVille_arrivee().getNom(),
                    c.getNb_place(),
                    c.getDate_depart(),
                    c.getPrix_personne()
                ));
            }
        }
        
        areaResultats.setText(sb.toString());
    }
    
    private void reinitialiserFiltres() {
        champDateDepart.setText("");
        champDateArrivee.setText("");
        champPaysDepart.setText("");
        champVilleDepart.setText("");
        champPaysArrivee.setText("");
        champVilleArrivee.setText("");
        champNbPersonnes.setText("");
        areaResultats.setText("");
        circuitsResultats.clear();
    }
}