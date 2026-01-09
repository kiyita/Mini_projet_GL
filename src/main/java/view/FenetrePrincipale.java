package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

import gestionnaire.GestionBDD;
import gestionnaire.GestionCircuits;
import model.Personne;
import model.Client;
import model.Agent;
import gestionnaire.SystemeComptes;

/**
 * Classe d'affichage principale
 */
public class FenetrePrincipale extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelContainer;
    private Personne utilisateurConnecte;
    private JLabel labelUtilisateur;
    private JLabel sousTitre;
    private JPanel panelBoutons;
    private JPanel panelAccueil;
    private FenetreReservations panelReservations;

    /**
     *
     * @param co
     */
    public FenetrePrincipale(Connection co) {

        //des qu'on ouvre l'application :
        GestionCircuits.supprimer_circuits_passes(this,co);

        setTitle("YuumiTour Operator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // pour que la bdd se ferme un jour
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                try {
                    GestionBDD.closeConnection();
                } catch (SQLException e) {
                    System.err.println("Erreur lors de la fermeture de la connexion");
                    e.printStackTrace();
                }
            }
        });

        // Créer le CardLayout pour switcher entre panels
        cardLayout = new CardLayout();
        panelContainer = new JPanel(cardLayout);
        
        // Ajouter le panel d'accueil
        panelAccueil = creerPanelAccueil();
        panelContainer.add(panelAccueil, "ACCUEIL");
        FenetreConnexion panelConnexion = new FenetreConnexion(this, co);
        panelContainer.add(panelConnexion, "CONNEXION");
        FenetreInscription panelInscription = new FenetreInscription(this, co);
        panelContainer.add(panelInscription, "INSCRIPTION");
        FenetreCircuit panelCircuits = new FenetreCircuit(this, co);
        panelContainer.add(panelCircuits, "CIRCUITS");
        panelReservations = new FenetreReservations(this, co);
        panelContainer.add(panelReservations, "RESERVATIONS");
        
        add(panelContainer);
        
        // Initialiser l'affichage avec les boutons non connecté
        mettreAJourAffichageUtilisateur(co);
        
        setVisible(true);
    }

    /**
     *
     * @return
     */
    private JPanel creerPanelAccueil() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));

        // Panel du haut avec l'info utilisateur
        JPanel panelHaut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        panelHaut.setBackground(new Color(200, 220, 255));
        labelUtilisateur = new JLabel("Non connecté");
        labelUtilisateur.setFont(new Font("Arial", Font.PLAIN, 12));
        panelHaut.add(labelUtilisateur);
        panel.add(panelHaut, BorderLayout.NORTH);

        // Panel titre + label utilisateur
        JPanel panelTitre = new JPanel(new GridLayout(2, 1));
        panelTitre.setBackground(new Color(240, 248, 255));

        JLabel titre = new JLabel("BIENVENUE SUR YUUMITOUR OPERATOR");
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        titre.setHorizontalAlignment(JLabel.CENTER);

        sousTitre = new JLabel("Non connecté");
        sousTitre.setFont(new Font("Arial", Font.PLAIN, 14));
        sousTitre.setHorizontalAlignment(JLabel.CENTER);

        panelTitre.add(titre);
        panelTitre.add(sousTitre);
        panel.add(panelTitre, BorderLayout.PAGE_START);

        // Container pour les boutons
        panelBoutons = new JPanel();
        panel.add(panelBoutons, BorderLayout.CENTER);

        return panel;
    }
    
    // Créer les boutons pour un utilisateur non connecté

    /**
     *
     */
    private void creerBoutonsNonConnecte() {
        panelBoutons.removeAll();
        panelBoutons.setLayout(new GridLayout(4, 1, 10, 10));
        panelBoutons.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        panelBoutons.setBackground(new Color(240, 248, 255));

        JButton btnCircuits = new JButton("Rechercher un circuit");
        JButton btnConnexion = new JButton("Se connecter");
        JButton btnInscription = new JButton("S'inscrire");
        JButton btnQuitter = new JButton("Quitter l'application");

        btnCircuits.addActionListener(e -> afficherPanel("CIRCUITS"));
        btnConnexion.addActionListener(e -> afficherPanel("CONNEXION"));
        btnInscription.addActionListener(e -> afficherPanel("INSCRIPTION"));
        btnQuitter.addActionListener(e -> System.exit(0));

        panelBoutons.add(btnCircuits);
        panelBoutons.add(btnConnexion);
        panelBoutons.add(btnInscription);
        panelBoutons.add(btnQuitter);
        
        panelBoutons.revalidate();
        panelBoutons.repaint();
    }
    
    // Créer les boutons pour un agent

    /**
     *
     * @param co
     */
    private void creerBoutonsAgent(Connection co) {
        panelBoutons.removeAll();
        panelBoutons.setLayout(new GridLayout(7, 1, 10, 10));
        panelBoutons.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        panelBoutons.setBackground(new Color(240, 248, 255));

        JButton btnCircuits = new JButton("Rechercher un circuit");
        JButton btnDeconnexion = new JButton("Se déconnecter");
        JButton btnCreer = new JButton("Créer un circuit");
        JButton btnModifier = new JButton("Modifier un circuit");
        JButton btnSupprimer = new JButton("Supprimer un circuit");
        JButton btnStats = new JButton("Regarder les statistiques");
        JButton btnQuitter = new JButton("Quitter l'application");

        btnCircuits.addActionListener(e -> afficherPanel("CIRCUITS"));
        btnDeconnexion.addActionListener(e -> deconnecter(co));
        btnCreer.addActionListener(e -> ouvrirCreationCircuit(co));
        btnModifier.addActionListener(e -> ouvrirModificationCircuit(co));
        btnSupprimer.addActionListener(e -> ouvrirSuppressionCircuit(co));
        btnStats.addActionListener(e -> ouvrirStatistiques(co));
        btnQuitter.addActionListener(e -> System.exit(0));

        panelBoutons.add(btnCircuits);
        panelBoutons.add(btnDeconnexion);
        panelBoutons.add(btnCreer);
        panelBoutons.add(btnModifier);
        panelBoutons.add(btnSupprimer);
        panelBoutons.add(btnStats);
        panelBoutons.add(btnQuitter);
        
        panelBoutons.revalidate();
        panelBoutons.repaint();
    }
    
    // Créer les boutons pour un client

    /**
     *
     * @param co
     */
    private void creerBoutonsClient(Connection co) {
        panelBoutons.removeAll();
        panelBoutons.setLayout(new GridLayout(5, 1, 10, 10));
        panelBoutons.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        panelBoutons.setBackground(new Color(240, 248, 255));

        JButton btnCircuits = new JButton("Rechercher un circuit");
        JButton btnDeconnexion = new JButton("Se déconnecter");
        JButton btnReservations = new JButton("Voir mes réservations");
        JButton btnQuitter = new JButton("Quitter l'application");

        btnCircuits.addActionListener(e -> afficherPanel("CIRCUITS"));
        btnDeconnexion.addActionListener(e -> deconnecter(co));
        btnReservations.addActionListener(e -> ouvrirReservations(co));
        btnQuitter.addActionListener(e -> System.exit(0));

        panelBoutons.add(btnCircuits);
        panelBoutons.add(btnDeconnexion);
        panelBoutons.add(btnReservations);
        panelBoutons.add(btnQuitter);
        
        panelBoutons.revalidate();
        panelBoutons.repaint();
    }
    
    // Ouvrir la création de circuit

    /**
     *
     * @param co
     */
    private void ouvrirCreationCircuit(Connection co) {
        FenetreCreationCircuit dialog = new FenetreCreationCircuit(this, co);
        dialog.setVisible(true);
    }
    
    // Ouvrir la modification de circuit

    /**
     *
     * @param co
     */
    private void ouvrirModificationCircuit(Connection co) {
        FenetreModificationCircuit dialog = new FenetreModificationCircuit(this, co);
        dialog.setVisible(true);
    }
    
    // Ouvrir la suppression de circuit

    /**
     *
     * @param co
     */
    private void ouvrirSuppressionCircuit(Connection co) {
        FenetreSuppressionCircuit dialog = new FenetreSuppressionCircuit(this, co);
        dialog.setVisible(true);
    }
    
    // Ouvrir les statistiques

    /**
     *
     * @param co
     */
    private void ouvrirStatistiques(Connection co) {
        FenetreStatistiques dialog = new FenetreStatistiques(this, this, co);
        dialog.setVisible(true);
    }
    
    // Ouvrir les réservations

    /**
     *
     * @param co
     */
    private void ouvrirReservations(Connection co) {
        if (utilisateurConnecte instanceof Client) {
            panelReservations.chargerReservations(co);
            afficherPanel("RESERVATIONS");
        } else {
            JOptionPane.showMessageDialog(this, "Vous devez être client pour accéder à vos réservations!", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Méthode pour afficher un panel spécifique

    /**
     *
     * @param nomPanel
     */
    public void afficherPanel(String nomPanel) {
        cardLayout.show(panelContainer, nomPanel);
    }
    
    // Méthode pour ajouter un panel

    /**
     *
     * @param nom
     * @param panel
     */
    public void ajouterPanel(String nom, JPanel panel) {
        panelContainer.add(panel, nom);
    }
    
    // Méthode pour obtenir l'utilisateur connecté

    /**
     *
     * @return
     */
    public Personne getUtilisateur() {
        return utilisateurConnecte;
    }
    
    // Méthode pour définir l'utilisateur connecté et mettre à jour l'affichage

    /**
     *
     * @param utilisateur
     * @param co
     */
    public void setUtilisateur(Personne utilisateur, Connection co) {
        this.utilisateurConnecte = utilisateur;
        mettreAJourAffichageUtilisateur(co);
    }
    
    // Mettre à jour l'affichage en fonction de l'utilisateur connecté

    /**
     *
     * @param co
     */
    private void mettreAJourAffichageUtilisateur(Connection co) {
        if (utilisateurConnecte == null) {
            labelUtilisateur.setText("Non connecté");
            sousTitre.setText("Non connecté");
            creerBoutonsNonConnecte();
        } else if (utilisateurConnecte instanceof Client) {
            Client client = (Client) utilisateurConnecte;
            labelUtilisateur.setText("Bonjour " + client.getPrenom() + " (" + client.getId_client() + ")");
            sousTitre.setText("Bonjour " + client.getPrenom() + " (" + client.getId_client() + ")");
            creerBoutonsClient(co);
        } else if (utilisateurConnecte instanceof Agent) {
            Agent agent = (Agent) utilisateurConnecte;
            labelUtilisateur.setText("Bonjour " + agent.getPrenom() + " (" + agent.getId_agent() + ")");
            sousTitre.setText("Bonjour " + agent.getPrenom() + " (" + agent.getId_agent() + ")");
            creerBoutonsAgent(co);
        }
    }
    
    // Déconnecter l'utilisateur

    /**
     *
     * @param co
     */
    private void deconnecter(Connection co) {
        // Appeler la méthode métier de SystemeComptes
        SystemeComptes.deconnexionGUI();
        utilisateurConnecte = null;
        mettreAJourAffichageUtilisateur(co);
        afficherPanel("ACCUEIL");
    }

    /**
     *
     * @param args
     */
    public static void main(String[] args) {
        try{
            Connection co = GestionBDD.getConnection();
            SwingUtilities.invokeLater(() -> new FenetrePrincipale(co));
        } catch (SQLException e) {
            System.out.println("Impossible d'établir la connexion avec la base de données");
            throw new RuntimeException(e);
        }

    }
}