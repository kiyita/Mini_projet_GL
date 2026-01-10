package model;

import gestionnaire.GestionBDD;
import gestionnaire.GestionReservations;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Classe appelée au lancement de l'application
 */
public class Main {
    // Lance l'interface graphique et la bdd

    /**
     *
     * @param args
     */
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



