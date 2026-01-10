package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

import gestionnaire.SystemeComptes;
import gestionnaire.GestionReservations;
import model.Personne;
import model.Client;

/**
 * Classe d'affichage pour la connexion
 */
public class FenetreConnexion extends JPanel {
    private FenetrePrincipale fenetrePrincipale;
    private JTextField champIdentifiant;
    private JPasswordField champMotDePasse;

    /**
     *
     * @param fenetrePrincipale
     * @param co
     */
    public FenetreConnexion(FenetrePrincipale fenetrePrincipale, Connection co) {
        this.fenetrePrincipale = fenetrePrincipale;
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
        JLabel titre = new JLabel("CONNEXION");
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setHorizontalAlignment(JLabel.CENTER);
        add(titre, BorderLayout.NORTH);
        
        // Formulaire
        JPanel panelFormulaire = new JPanel(new GridLayout(2, 2, 10, 10));
        panelFormulaire.setBorder(BorderFactory.createEmptyBorder(50, 150, 50, 150));
        panelFormulaire.setBackground(new Color(240, 248, 255));
        
        champIdentifiant = new JTextField();
        champMotDePasse = new JPasswordField();
        
        panelFormulaire.add(new JLabel("Identifiant :"));
        panelFormulaire.add(champIdentifiant);
        panelFormulaire.add(new JLabel("Mot de passe :"));
        panelFormulaire.add(champMotDePasse);
        
        add(panelFormulaire, BorderLayout.CENTER);
        
        // Boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBoutons.setBackground(new Color(240, 248, 255));
        
        JButton btnConnexion = new JButton("Se connecter");
        JButton btnRetour = new JButton("Retour");
        
        btnConnexion.addActionListener(e -> traiterConnexion(co));
        btnRetour.addActionListener(e -> fenetrePrincipale.afficherPanel("ACCUEIL"));
        
        panelBoutons.add(btnConnexion);
        panelBoutons.add(btnRetour);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    /**
     *
     * @param co
     */
    private void traiterConnexion(Connection co) {
        String identifiant = champIdentifiant.getText();
        String motDePasse = new String(champMotDePasse.getPassword());
        
        if (identifiant.isEmpty() || motDePasse.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // Appeler la nouvelle méthode de connexion GUI
            try {
                Personne utilisateur = SystemeComptes.connexionGUI(identifiant, motDePasse,co);
                
                if (utilisateur != null) {
                    fenetrePrincipale.setUtilisateur(utilisateur, co);
                    JOptionPane.showMessageDialog(this, "Connexion réussie!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Si c'est un client, vérifier et supprimer les réservations impayées
                    if (utilisateur instanceof Client) {
                        Client client = (Client) utilisateur;
                        GestionReservations.supprimer_reservation_impayeeGUI(client.getId_client(), co);
                        GestionReservations.verifier_paiement_restantGUI(client.getId_client(), co);
                    }
                    
                    fenetrePrincipale.afficherPanel("ACCUEIL");
                } else {
                    JOptionPane.showMessageDialog(this, "Identifiants incorrects!", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la connexion: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}