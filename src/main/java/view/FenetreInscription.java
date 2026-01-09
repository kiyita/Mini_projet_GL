package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

import gestionnaire.SystemeComptes;
import model.Agent;
import model.Client;
import model.Personne;

/**
 * Classe d'affichage pour les inscriptions
 */
public class FenetreInscription extends JPanel {
    private FenetrePrincipale fenetrePrincipale;
    private JTextField champNom;
    private JTextField champPrenom;
    private JTextField champAdresse;
    private JTextField champTelephone;
    private JPasswordField champMotDePasse;
    private JComboBox<String> comboType;

    /**
     *
     * @param fenetrePrincipale
     * @param co
     */
    public FenetreInscription(FenetrePrincipale fenetrePrincipale, Connection co) {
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
        JLabel titre = new JLabel("INSCRIPTION");
        titre.setFont(new Font("Arial", Font.BOLD, 20));
        titre.setHorizontalAlignment(JLabel.CENTER);
        add(titre, BorderLayout.NORTH);

        // Formulaire
        JPanel panelFormulaire = new JPanel(new GridLayout(6, 2, 10, 10));
        panelFormulaire.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        panelFormulaire.setBackground(new Color(240, 248, 255));

        champNom = new JTextField();
        champPrenom = new JTextField();
        champAdresse = new JTextField();
        champTelephone = new JTextField();
        champMotDePasse = new JPasswordField();
        comboType = new JComboBox<>(new String[]{"Client", "Agent"});

        panelFormulaire.add(new JLabel("Nom :"));
        panelFormulaire.add(champNom);
        panelFormulaire.add(new JLabel("Prénom :"));
        panelFormulaire.add(champPrenom);
        panelFormulaire.add(new JLabel("Adresse :"));
        panelFormulaire.add(champAdresse);
        panelFormulaire.add(new JLabel("Téléphone :"));
        panelFormulaire.add(champTelephone);
        panelFormulaire.add(new JLabel("Mot de passe :"));
        panelFormulaire.add(champMotDePasse);
        panelFormulaire.add(new JLabel("Type de compte :"));
        panelFormulaire.add(comboType);

        add(panelFormulaire, BorderLayout.CENTER);

        // Boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBoutons.setBackground(new Color(240, 248, 255));

        JButton btnInscrire = new JButton("S'inscrire");
        JButton btnRetour = new JButton("Retour");

        btnInscrire.addActionListener(e -> traiterInscription(co));
        btnRetour.addActionListener(e -> fenetrePrincipale.afficherPanel("ACCUEIL"));

        panelBoutons.add(btnInscrire);
        panelBoutons.add(btnRetour);
        add(panelBoutons, BorderLayout.SOUTH);
    }

    /**
     *
     * @param co
     */
    private void traiterInscription(Connection co) {
        String nom = champNom.getText();
        String prenom = champPrenom.getText();
        String adresse = champAdresse.getText();
        String telephone = champTelephone.getText();
        String motDePasse = new String(champMotDePasse.getPassword());
        String typeCompte = (String) comboType.getSelectedItem();

        if (nom.isEmpty() || prenom.isEmpty() || adresse.isEmpty() || telephone.isEmpty() || motDePasse.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int tel;
            try {
                tel = Integer.parseInt(telephone);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Le téléphone doit être un nombre: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String type = typeCompte.equals("Client") ? "c" : "a";

            Personne utilisateur = SystemeComptes.inscriptionGUI(nom, prenom, adresse, tel, motDePasse, type, co);

            if (utilisateur != null) {
                String idUtilisateur = "";
                if (utilisateur instanceof Client) {
                    Client client = (Client) utilisateur;
                    idUtilisateur = client.getId_client();
                } else if (utilisateur instanceof Agent) {
                    Agent agent = (Agent) utilisateur;
                    idUtilisateur = agent.getId_agent();
                }
                JOptionPane.showMessageDialog(this, "Inscription réussie! Identifiant: " + idUtilisateur, "Succès", JOptionPane.INFORMATION_MESSAGE);
                fenetrePrincipale.setUtilisateur(utilisateur, co);
                fenetrePrincipale.afficherPanel("ACCUEIL");
            } else {
                JOptionPane.showMessageDialog(this, "Erreur lors de l'inscription!", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'inscription: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}