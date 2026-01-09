package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.util.ArrayList;
import gestionnaire.GestionCircuits;
import model.Circuit;
import model.Personne;
import model.Client;

/**
 * Classe d'affichage pour les circuits
 */
public class FenetreCircuit extends JPanel {
    private FenetrePrincipale fenetrePrincipale;
    private JTextField champDateDepart;
    private JTextField champDateArrivee;
    private JTextField champPaysDepart;
    private JTextField champVilleDepart;
    private JTextField champPaysArrivee;
    private JTextField champVilleArrivee;
    private JTextField champNbPersonnes;
    private JList<String> listeCircuits;
    private JTextArea areaDetails;
    private ArrayList<Circuit> circuitsResultats;
    private JButton btnReserver;

    /**
     *
     * @param fenetrePrincipale
     * @param co
     */
    public FenetreCircuit(FenetrePrincipale fenetrePrincipale, Connection co) {
        this.fenetrePrincipale = fenetrePrincipale;
        this.circuitsResultats = new ArrayList<>();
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
        
        JPanel panelCenter = new JPanel(new GridLayout(1, 2, 10, 10));
        panelCenter.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panneau gauche : filtres et liste de circuits
        JPanel panelGauche = new JPanel(new BorderLayout());
        panelGauche.add(panelFiltres, BorderLayout.NORTH);
        
        // Liste des circuits
        listeCircuits = new JList<>();
        listeCircuits.setFont(new Font("Arial", Font.PLAIN, 12));
        listeCircuits.addListSelectionListener(e -> {
            afficherDetailsCircuitSelectionne();
            mettreAJourBoutonReserver();
        });
        JScrollPane scrollListe = new JScrollPane(listeCircuits);
        panelGauche.add(scrollListe, BorderLayout.CENTER);
        
        panelCenter.add(panelGauche);
        
        // Panneau droit : détails du circuit
        areaDetails = new JTextArea();
        areaDetails.setEditable(false);
        areaDetails.setFont(new Font("Arial", Font.PLAIN, 12));
        areaDetails.setText("Sélectionnez un circuit pour voir ses détails");
        JScrollPane scrollDetails = new JScrollPane(areaDetails);
        panelCenter.add(scrollDetails);
        
        add(panelCenter, BorderLayout.CENTER);
        
        // Boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBoutons.setBackground(new Color(240, 248, 255));
        
        JButton btnRechercher = new JButton("Rechercher");
        JButton btnReinitialiser = new JButton("Réinitialiser");
        JButton btnVoirDetails = new JButton("Voir les détails complets");
        btnReserver = new JButton("Réserver");
        btnReserver.setVisible(false);  // Masquer au départ
        JButton btnRetour = new JButton("Retour");
        
        btnRechercher.addActionListener(e -> effectuerRecherche(co));
        btnReinitialiser.addActionListener(e -> reinitialiserFiltres());
        btnVoirDetails.addActionListener(e -> ouvrirDetailsComplets());
        btnReserver.addActionListener(e -> reserverCircuit(co));
        btnRetour.addActionListener(e -> fenetrePrincipale.afficherPanel("ACCUEIL"));
        
        panelBoutons.add(btnRechercher);
        panelBoutons.add(btnReinitialiser);
        panelBoutons.add(btnVoirDetails);
        panelBoutons.add(btnReserver);
        panelBoutons.add(btnRetour);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    /**
     *
     * @param co
     */
    private void effectuerRecherche(Connection co) {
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
            circuitsResultats = GestionCircuits.filtrage_circuitsGUI(dateDepart, dateArrivee, paysDepart, villeDepart, paysArrivee, villeArrivee, nbPersonnes, co, this);
            afficherListeCircuits();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la recherche: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     *
     */
    private void afficherListeCircuits() {
        if (circuitsResultats.isEmpty()) {
            String[] vide = {"Aucun circuit trouvé"};
            listeCircuits.setListData(vide);
            areaDetails.setText("Aucun circuit ne correspond à vos critères.");
        } else {
            String[] items = new String[circuitsResultats.size()];
            for (int i = 0; i < circuitsResultats.size(); i++) {
                Circuit c = circuitsResultats.get(i);
                items[i] = String.format("ID: %d | %s → %s | %s | %d€",
                    c.getId_circuit(),
                    c.getVille_depart().getNom(),
                    c.getVille_arrivee().getNom(),
                    c.getDate_depart(),
                    c.getPrix_personne()
                );
            }
            listeCircuits.setListData(items);
            areaDetails.setText("Sélectionnez un circuit pour voir ses détails");
        }
    }

    /**
     *
     */
    private void afficherDetailsCircuitSelectionne() {
        int index = listeCircuits.getSelectedIndex();
        if (index >= 0 && index < circuitsResultats.size()) {
            Circuit c = circuitsResultats.get(index);
            StringBuilder sb = new StringBuilder();
            sb.append("=== DÉTAILS DU CIRCUIT #").append(c.getId_circuit()).append(" ===\n\n");
            sb.append("Départ: ").append(c.getVille_depart().getNom())
                .append(" (").append(c.getVille_depart().getPays()).append(")\n");
            sb.append("Arrivée: ").append(c.getVille_arrivee().getNom())
                .append(" (").append(c.getVille_arrivee().getPays()).append(")\n\n");
            sb.append("Date départ: ").append(c.getDate_depart()).append("\n");
            sb.append("Date arrivée: ").append(c.getDate_arrivee()).append("\n\n");
            sb.append("Places disponibles: ").append(c.getNb_place()).append("\n");
            sb.append("Prix par personne: ").append(c.getPrix_personne()).append("€\n");
            sb.append("Nombre de journées: ").append(c.getSuite_deplacements().size()).append("\n");
            areaDetails.setText(sb.toString());
        }
    }

    /**
     *
     */
    private void mettreAJourBoutonReserver() {
        int selectedIndex = listeCircuits.getSelectedIndex();
        btnReserver.setVisible(selectedIndex >= 0);
    }

    /**
     *
     * @param co
     */
    private void reserverCircuit(Connection co) {
        int selectedIndex = listeCircuits.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < circuitsResultats.size()) {
            // Vérifier si l'utilisateur est connecté
            Personne utilisateur = fenetrePrincipale.getUtilisateur();
            if (utilisateur == null) {
                int option = JOptionPane.showConfirmDialog(this, 
                    "Vous devez être connecté pour réserver un circuit.\nVoulez-vous vous connecter ?", 
                    "Connexion requise", 
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);
                if (option == JOptionPane.YES_OPTION) {
                    fenetrePrincipale.afficherPanel("CONNEXION");
                }
                return;
            }
            
            // Vérifier que l'utilisateur est un Client (pas un Agent)
            if (!(utilisateur instanceof Client)) {
                JOptionPane.showMessageDialog(this, 
                    "Vous devez être connecté en tant que client pour réserver un circuit.\n" +
                    "Veuillez vous déconnecter et vous reconnecter avec un compte client.", 
                    "Accès refusé", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // L'utilisateur est un client connecté, ouvrir la fenêtre de réservation
            Circuit circuitSelectionne = circuitsResultats.get(selectedIndex);
            FenetreReservationCircuit fenetre = new FenetreReservationCircuit((JFrame) SwingUtilities.getWindowAncestor(this), utilisateur, circuitSelectionne, co);
            fenetre.setVisible(true);
        }
    }

    /**
     *
     */
    private void ouvrirDetailsComplets() {
        int index = listeCircuits.getSelectedIndex();
        if (index >= 0 && index < circuitsResultats.size()) {
            Circuit c = circuitsResultats.get(index);
            JDialog dialogDetails = new JDialog();
            dialogDetails.setTitle("Détails Circuit #" + c.getId_circuit());
            dialogDetails.setSize(600, 500);
            dialogDetails.setLocationRelativeTo(fenetrePrincipale);
            dialogDetails.setModal(true);
            
            JTextArea areaDetailsComplets = new JTextArea();
            areaDetailsComplets.setEditable(false);
            areaDetailsComplets.setFont(new Font("Arial", Font.PLAIN, 12));
            areaDetailsComplets.setText(genererDetailsComplets(c));
            
            dialogDetails.add(new JScrollPane(areaDetailsComplets), BorderLayout.CENTER);
            
            JPanel panelBoutonsDialog = new JPanel();
            JButton btnFermer = new JButton("Fermer");
            btnFermer.addActionListener(e -> dialogDetails.dispose());
            panelBoutonsDialog.add(btnFermer);
            dialogDetails.add(panelBoutonsDialog, BorderLayout.SOUTH);
            
            dialogDetails.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un circuit", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     *
     * @param c
     * @return
     */
    private String genererDetailsComplets(Circuit c) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DÉTAILS COMPLETS DU CIRCUIT #").append(c.getId_circuit()).append(" ===\n\n");
        sb.append("INFORMATIONS GÉNÉRALES\n");
        sb.append("======================\n");
        sb.append("Départ: ").append(c.getVille_depart().getNom())
            .append(" (").append(c.getVille_depart().getPays()).append(")\n");
        sb.append("Arrivée: ").append(c.getVille_arrivee().getNom())
            .append(" (").append(c.getVille_arrivee().getPays()).append(")\n");
        sb.append("Date départ: ").append(c.getDate_depart()).append("\n");
        sb.append("Date arrivée: ").append(c.getDate_arrivee()).append("\n");
        sb.append("Places disponibles: ").append(c.getNb_place()).append("\n");
        sb.append("Prix par personne: ").append(c.getPrix_personne()).append("€\n\n");
        
        sb.append("JOURNÉES DU CIRCUIT\n");
        sb.append("==================\n");
        for (int i = 0; i < c.getSuite_deplacements().size(); i++) {
            sb.append("\nJournée ").append(i + 1).append(":\n");
            sb.append("  Départ: ").append(c.getSuite_deplacements().get(i).getVille_depart().getNom())
                .append(" à ").append(c.getSuite_deplacements().get(i).getDate_depart()).append("\n");
            sb.append("  Arrivée: ").append(c.getSuite_deplacements().get(i).getVille_arrivee().getNom())
                .append(" à ").append(c.getSuite_deplacements().get(i).getDate_arrivee()).append("\n");
        }
        
        return sb.toString();
    }

    /**
     *
     */
    private void reinitialiserFiltres() {
        champDateDepart.setText("");
        champDateArrivee.setText("");
        champPaysDepart.setText("");
        champVilleDepart.setText("");
        champPaysArrivee.setText("");
        champVilleArrivee.setText("");
        champNbPersonnes.setText("");
        areaDetails.setText("Sélectionnez un circuit pour voir ses détails");
        listeCircuits.setListData(new String[0]);
        circuitsResultats.clear();
    }
}