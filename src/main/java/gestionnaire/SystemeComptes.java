package gestionnaire;

import model.Personne;

public class SystemeComptes {

    //CONSTRUCTEURS

    public SystemeComptes() {
    }

    //METHODES

    @Override
    public String toString() {
        return "SystemeComptes{}";
    }

    public static Personne connexion() {
        //méthode pour la connexion des utilisateurs
        System.out.println("Entrez votre identifiant client :");
        String id_client = new java.util.Scanner(System.in).nextLine();
        System.out.println("Entrez votre mot de passe:");
        String mdp = new java.util.Scanner(System.in).nextLine();
        System.out.println("Connexion réussie pour: " + id_client); //à modif avec vérif dans BDD
        return null;
        
    }

    public static Personne inscription() {
        //méthode pour la création de compte utilisateur
        System.out.println("Entrez votre nom :");
        String nom = new java.util.Scanner(System.in).nextLine();

        System.out.println("Entrez votre prenom :");
        String prenom = new java.util.Scanner(System.in).nextLine();

        System.out.println("Entrez votre email :");
        String email = new java.util.Scanner(System.in).nextLine();

        System.out.println("Entrez votre adresse :");
        String adresse = new java.util.Scanner(System.in).nextLine();

        System.out.println("Entrez votre téléphone :");
        String telephone = new java.util.Scanner(System.in).nextLine();

        System.out.println("Entrez un mot de passe :");
        String mdp = new java.util.Scanner(System.in).nextLine();
        
        System.out.println("Inscription réussie pour: " + prenom + " " + nom);
        System.out.println("Votre identifiant client est: " + email);//à modif avec le vrai id_client
        return null;
    }

    public static void deconnexion() {
        //méthode pour la déconnexion des utilisateurs
    }

    public static void afficher_reservations(Personne est_connecte) {
        //méthode pour afficher les réservations d'un utilisateur
    }

    public static void calculer_stats_utilisateurs() {
        //méthode pour calculer les statistiques des utilisateurs
    }
}
