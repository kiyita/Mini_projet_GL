package gestionnaire;

import java.util.ArrayList;
import java.util.Objects;

public class GestionCircuits {

    //CONSTRUCTEUR

    public GestionCircuits() {
    }

    //METHODES

    @Override
    public String toString() {
        return "GestionCircuits{}";
    }

    public static void filtrage_circuits() {
        //méthode pour filtrer les circuits selon les choix de l'utilisateur
        //date départ
        System.out.println("Choix de la date de départ au format yyyy-MM-dd, si vous n'avez pas de préférence, laissez vide:");
        String date_depart = new java.util.Scanner(System.in).nextLine();
        if (!date_depart.isEmpty()) {
            if (!date_depart.matches("\\d{4}-\\d{2}-\\d{2}")) {
                System.out.println("Format de date invalide. Veuillez utiliser le format yyyy-MM-dd");
                return;
            }
        }
        //date arrivée
        System.out.println("Choix de la date d'arrivée au format yyyy-MM-dd, si vous n'avez pas de préférence, laissez vide:");
        String date_arrivee = new java.util.Scanner(System.in).nextLine();
        if (!date_arrivee.isEmpty()) {
            if (!date_arrivee.matches("\\d{4}-\\d{2}-\\d{2}")) {
                System.out.println("Format de date invalide. Veuillez utiliser le format yyyy-MM-dd");
                return;
            }
        }
        //pays départ
        System.out.println("Choix du pays de départ, si vous n'avez pas de préférence, laissez vide:");
        String pays_depart = new java.util.Scanner(System.in).nextLine();
        //ville départ
        System.out.println("Choix de la ville de départ, si vous n'avez pas de préférence, laissez vide:");
        String ville_depart = new java.util.Scanner(System.in).nextLine();
        //pays arrivée
        System.out.println("Choix du pays d'arrivée, si vous n'avez pas de préférence, laissez vide:");
        String pays_arrivee = new java.util.Scanner(System.in).nextLine();
        //ville arrivée
        System.out.println("Choix de la ville d'arrivée, si vous n'avez pas de préférence, laissez vide:");
        String ville_arrivee = new java.util.Scanner(System.in).nextLine();
        //pays passage
        System.out.println("Choix du pays de passage, si vous n'avez pas de préférence, laissez vide:");
        String pays_passage = new java.util.Scanner(System.in).nextLine();
        //ville passage
        System.out.println("Choix d'une ville de passage, si vous n'avez pas de préférence, laissez vide:");
        String ville_passage = new java.util.Scanner(System.in).nextLine();
        //nombre de personnes
        System.out.println("Choix du nombre de personnes, si vous n'avez pas de préférence, laissez vide:");
        String nb_personnes_str = new java.util.Scanner(System.in).nextLine();
    }

    public static void affichage_circuits() {
        //méthode pour afficher les circuits filtrés
    }

    public static void creation_circuit() {
        //méthode pour créer un circuit
        System.out.println("Création d'un nouveau circuit");
        //ville de départ
        System.out.println("Ville de départ:");
        String ville_depart = new java.util.Scanner(System.in).nextLine();
        //ville d'arrivée
        System.out.println("Ville d'arrivée:");
        String ville_arrivee = new java.util.Scanner(System.in).nextLine();
        //date de départ
        System.out.println("Date de départ (yyyy-MM-dd):");
        String date_depart = new java.util.Scanner(System.in).nextLine();
        //date d'arrivée
        System.out.println("Date d'arrivée (yyyy-MM-dd):");
        String date_arrivee = new java.util.Scanner(System.in).nextLine();
        //nombre de places
        System.out.println("Nombre de places:");
        int nb_places = Integer.parseInt(new java.util.Scanner(System.in).nextLine());
        //prix par personne
        System.out.println("Prix par personne:");
        double prix_personne = Double.parseDouble(new java.util.Scanner(System.in).nextLine());
    }

    public static void modification_circuit() {
        //méthode pour modifier un circuit
        System.out.println("Modification d'un circuit existant");
        System.out.println("Liste des circuits existants:");
        //affichage des circuits existants (à implémenter)
        System.out.println("Entrez l'ID du circuit à modifier:");
        String id_circuit = new java.util.Scanner(System.in).nextLine();
    }

    public static void suppression_circuit() {
        //méthode pour supprimer un circuit
        System.out.println("Suppression d'un circuit existant");
        System.out.println("Liste des circuits existants:");
        //affichage des circuits existants (à implémenter)
        System.out.println("Entrez l'ID du circuit à supprimer:");
        String id_circuit = new java.util.Scanner(System.in).nextLine();
    }

    public static void modification_journee() {
        //méthode pour modifier une journée d'un circuit
    }

    public static void nettoyer_circuits_passes() {
        //méthode pour nettoyer les circuits passés
    }

    public static void affichage_details_circuit() {
        //méthode pour afficher les détails d'un circuit
    }

    public static void affichage_detail_journalier() {
        //méthode pour afficher les détails d'une journée
    }
}
