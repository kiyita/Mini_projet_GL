package model;

import javax.swing.*;

public class Main {
    // Va gérer tout ce qui est accueil et choix par l'utilisateur pour appeler les méthodes
    // liées aux autres classes par la suite

    public static void main(String[] args) {
    // Lancer l'interface graphique au lieu du menu texte
    SwingUtilities.invokeLater(() -> new view.FenetrePrincipale());
    }
}



