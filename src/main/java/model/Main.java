package model;

import gestionnaire.GestionBDD;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    // Va gérer tout ce qui est accueil et choix par l'utilisateur pour appeler les méthodes
    // liées aux autres classes par la suite

    public static void main(String[] args) {
        try{
            Connection co = GestionBDD.getConnection();
            // Lancer l'interface graphique au lieu du menu texte
            SwingUtilities.invokeLater(() -> new view.FenetrePrincipale(co));
        } catch (SQLException e) {
            System.out.println("Impossible d'établir la connexion avec la base de données");
            throw new RuntimeException(e);
        }

    }
}



