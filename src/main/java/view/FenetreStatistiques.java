package view;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import gestionnaire.SystemeComptes;

/**
 * Classe d'affichage pour les statistiques
 */
public class FenetreStatistiques extends JDialog {
    private FenetrePrincipale fenetrePrincipale;

    /**
     *
     * @param parent
     * @param fenetrePrincipale
     * @param co
     */
    public FenetreStatistiques(JFrame parent, FenetrePrincipale fenetrePrincipale, Connection co) {
        super(parent, "Statistiques YuumiTour", true);
        this.fenetrePrincipale = fenetrePrincipale;
        setSize(600, 600);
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

        // Titre
        JLabel titre = new JLabel("STATISTIQUES");
        titre.setFont(new Font("Arial", Font.BOLD, 18));
        titre.setHorizontalAlignment(JLabel.CENTER);
        panel.add(titre, BorderLayout.NORTH);

        // Text area pour afficher les stats
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setLineWrap(false);
        textArea.setText("Cliquez sur un bouton pour afficher des statistiques...");
        JScrollPane scrollPane = new JScrollPane(textArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnStatistiques = new JButton("Voir les statistiques");
        JButton btnFermer = new JButton("Fermer");

        btnStatistiques.addActionListener(e -> afficherStatistiques(textArea, co));
        btnFermer.addActionListener(e -> dispose());

        panelBoutons.add(btnStatistiques);
        panelBoutons.add(btnFermer);

        panel.add(panelBoutons, BorderLayout.SOUTH);

        add(panel);
    }

    /**
     *
     * @param textArea
     * @param co
     */
    private void afficherStatistiques(JTextArea textArea, Connection co) {
        String stats = SystemeComptes.calculer_stats_utilisateurGUI((JFrame) getParent(), co);
        if (stats != null) {
            textArea.setText(stats);
        }
    }
}
