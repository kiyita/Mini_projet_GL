package model;
import gestionnaire.SystemeComptes;
import gestionnaire.GestionReservations;
import gestionnaire.GestionCircuits;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    // Va gérer tout ce qui est accueil et choix par l'utilisateur pour appeler les méthodes
    // liées aux autres classes par la suite

    public static void main(String[] args) {
        Personne est_connecte = null;
        accueil();
        int choix = propositions_accueil(est_connecte);
        choix_utilisateur(choix, est_connecte);
    }

    public static void accueil() {
        System.out.println("============================================");
        System.out.println("===== BIENVENUE SUR YUUMITOUR OPERATOR =====");
        System.out.println("============================================");
        System.out.println("      |\\      _,,,---,,_");
        System.out.println("ZZZzz /,`.-'`'    -.  ;-;;,_");
        System.out.println("     |,4-  ) )-,_. ,\\ (  `'-'");
        System.out.println("    '---''(_/--'  `-'\\_)  Hiiii ");
    }

    public static void choix_utilisateur(int choix, Personne est_connecte) {
        //filtre le choix de l'utilisateur et appelle les méthodes correspondantes
        System.out.println("Vous avez choisi l'option: " + choix);
        if  (choix == 6) {
            return;
        }
        else if (choix == 3 && est_connecte == null) {
            est_connecte = SystemeComptes.connexion();
            choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
        }
        else if (choix == 4 && est_connecte == null) {
            est_connecte = SystemeComptes.inscription();
            choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
        }
        else if  (choix == 1) {
            ArrayList<Circuit> circuits = GestionCircuits.filtrage_circuits();
            GestionCircuits.affichage_circuits(circuits);
        }
        else if  (choix == 2) {
            GestionCircuits.creation_circuit();
        }
        else if (choix == 4 && est_connecte != null) {
            SystemeComptes.afficher_reservations(est_connecte);
            System.out.println();
        }
        else if (choix == 3 && est_connecte != null) {
            SystemeComptes.deconnexion();
        }
        else if(choix == 5 ){
            SystemeComptes.calculer_stats_utilisateurs();
        }
    }

    public static int propositions_accueil(Personne est_connecte) {
        //propositions faites à l'utilisateur à l'accueil et récupération de son choix
        System.out.println("============================================");
        System.out.println("=========== Faites votre choix! ============");
        System.out.println("============================================");
        System.out.println("1. Rechercher un circuit existant");
        System.out.println("2. Créer un nouveau circuit");
        if (est_connecte == null) {
            System.out.println("3. Se connecter");
            System.out.println("4. S'inscrire");
        }
        else {
            System.out.println("3. Se déconnecter");
            System.out.println("4. Voir mes réservations");
        }
        System.out.println("5. Regarder les statistiques");
        System.out.println("6. Quitter l'application");
        Scanner scanner = new Scanner(System.in);
        int choix = -1;
        while (choix < 1 || choix > 6) {
            System.out.print("Votre choix: ");
            if (scanner.hasNextInt()) {
                choix = scanner.nextInt();
                if (choix < 1 || choix > 6) {
                    System.out.println("Choix invalide. Veuillez entrer un nombre entre 1 et 6.");
                }
            } else {
                scanner.nextLine();
                System.out.println("Entrée invalide. Veuillez entrer un nombre.");
            }
        }
        return choix;
    }
}
