package model;
import gestionnaire.GestionBDD;
import gestionnaire.SystemeComptes;
import gestionnaire.GestionReservations;
import gestionnaire.GestionCircuits;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Scanner;
import model.Client;
import model.Agent;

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

        // Menu non connecté
        if (est_connecte == null) {
            if (choix == 1) {
                ArrayList<Circuit> circuits = GestionCircuits.filtrage_circuits();
                GestionCircuits.affichage_circuits(circuits, est_connecte);
                choix_utilisateur(propositions_accueil(null), null);
            }
            else if (choix == 2) {
                est_connecte = SystemeComptes.connexion();
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 3) {
                est_connecte = SystemeComptes.inscription();
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 4) {
                try{
                    GestionBDD.closeConnection();
                }catch (SQLException e){
                    System.out.println("Erreur lors de la fermeture de l'accès à la base de données, "+e.getMessage());
                }
                return;
            }
        }
        // Menu client connecté
        else if (est_connecte instanceof Client) {
            if (choix == 1) {
                ArrayList<Circuit> circuits = GestionCircuits.filtrage_circuits();
                GestionCircuits.affichage_circuits(circuits,est_connecte);
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 2) {
                SystemeComptes.deconnexion();
                choix_utilisateur(propositions_accueil(null), null);
            }
            else if (choix == 3) {
                SystemeComptes.afficher_reservations(est_connecte);
                System.out.println();
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 4) {
                // Payer acompte en cours
                //GestionReservations.paiement_restant(est_connecte);
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 5) {
                /// /////////quand on fait 5 on se fait déconnecter mais on ne sort pas de l'appli
                try{
                    GestionBDD.closeConnection();
                }catch (SQLException e){
                    System.out.println("Erreur lors de la fermeture de l'accès à la base de données, "+e.getMessage());
                }
                return;
            }
        }
        // Menu agent connecté
        else if (est_connecte instanceof Agent) {
            if (choix == 1) {
                ArrayList<Circuit> circuits = GestionCircuits.filtrage_circuits();
                GestionCircuits.affichage_circuits(circuits,est_connecte);
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 2) {
                SystemeComptes.deconnexion();
                choix_utilisateur(propositions_accueil(null), null);
            }
            else if (choix == 3) {
                GestionCircuits.creation_circuit();
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 4) {
                GestionCircuits.modification_circuit();
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 5) {
                GestionCircuits.suppression_circuit();
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 6) {
                SystemeComptes.calculer_stats_utilisateurs();
                choix_utilisateur(propositions_accueil(est_connecte), est_connecte);
            }
            else if (choix == 7) {
                try{
                    GestionBDD.closeConnection();
                }catch (SQLException e){
                    System.out.println("Erreur lors de la fermeture de l'accès à la base de données, "+e.getMessage());
                }
                return;
            }
        }
    }

    public static int propositions_accueil(Personne est_connecte) {
        //propositions faites à l'utilisateur à l'accueil et récupération de son choix
        System.out.println("============================================");
        System.out.println("=========== Faites votre choix! ============");
        System.out.println("============================================");
        System.out.println("1. Rechercher un circuit existant");

        if (est_connecte == null) {
            // Menu non connecté
            System.out.println("2. Se connecter");
            System.out.println("3. S'inscrire");
            System.out.println("4. Quitter l'application");
            return obtenirChoix(4);
        }
        else if (est_connecte instanceof Client) {
            // Menu client connecté
            System.out.println("2. Se déconnecter");
            System.out.println("3. Voir mes réservations");
            System.out.println("4. Payer acompte en cours");
            System.out.println("5. Quitter l'application");
            return obtenirChoix(5);
        }
        else if (est_connecte instanceof Agent) {
            // Menu agent connecté
            System.out.println("2. Se déconnecter");
            System.out.println("3. Créer un circuit");
            System.out.println("4. Modifier un circuit");
            System.out.println("5. Supprimer un circuit");
            System.out.println("6. Regarder les statistiques");
            System.out.println("7. Quitter l'application");
            return obtenirChoix(7);
        }

        return -1;
    }

    private static int obtenirChoix(int max) {
        Scanner scanner = new Scanner(System.in);
        int choix = -1;
        while (choix < 1 || choix > max) {
            System.out.print("Votre choix: ");
            if (scanner.hasNextInt()) {
                choix = scanner.nextInt();
                if (choix < 1 || choix > max) {
                    System.out.println("Choix invalide. Veuillez entrer un nombre entre 1 et " + max + ".");
                }
            } else {
                scanner.nextLine();
                System.out.println("Entrée invalide. Veuillez entrer un nombre.");
            }
        }
        return choix;
    }
}



