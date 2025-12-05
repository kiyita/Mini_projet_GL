package model;
import gestionnaire.SystemeComptes;
import gestionnaire.GestionReservations;
import gestionnaire.GestionCircuits;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    // Va gérer tout ce qui est accueil et choix par l'utilisateur pour appeler les méthodes
    // liées aux autres classes par la suite

    public static void main(String[] args) {
        accueil();
        int choix = choix_accueil();
        System.out.println("Vous avez choisi l'option: " + choix);
        if  (choix == 5) {
            return;
        }
        if (choix == 3) {
            SystemeComptes.connexion();
        }
        if (choix == 4) {
            SystemeComptes.inscription();
        }
        if  (choix == 1) {
            choix_circuit();
        }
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

    public static int choix_accueil() {
        //choix initial, si l'utilisateur n'est pas connecté
        System.out.println("============================================");
        System.out.println("=========== Faites votre choix! ============");
        System.out.println("============================================");
        System.out.println("1. Rechercher un circuit existant");
        System.out.println("2. Créer un nouveau circuit");
        System.out.println("3. Se connecter");
        System.out.println("4. S'inscrire");
        System.out.println("5. Quitter l'application");
        Scanner scanner = new Scanner(System.in);
        int choix = -1;
        while (choix < 1 || choix > 5) {
            System.out.print("Votre choix: ");
            if (scanner.hasNextInt()) {
                choix = scanner.nextInt();
                if (choix < 1 || choix > 5) {
                    System.out.println("Choix invalide. Veuillez entrer un nombre entre 1 et 5.");
                }
            } else {
                scanner.nextLine();
                System.out.println("Entrée invalide. Veuillez entrer un nombre.");
            }
        }
        return choix;
    }

    public static void choix_circuit() {
        //lance les choix pour le circuits -> filtrage réalisé avec GestionCircuits
        //Est ce qu'on pose les questions ici ou dans GestionCircuits ?
        System.out.println("choix_circuit");
        GestionCircuits.filtrage_circuits();
    }

}
