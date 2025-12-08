package gestionnaire;

import model.Client;
import model.Personne;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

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

    public static Personne deconnexion() {
        //méthode pour la déconnexion des utilisateurs
        System.out.println("Deconnexion effectuée");
        return null;
    }

    public static void afficher_reservations(Client c) throws SQLException {
        //méthode pour afficher les réservations d'un utilisateur

        //aller chercher dans la BDD dans la table Reservation toutes les occurences qui ont p pour clienttry {
        try {
            Connection co = GestionBDD.getConnection();
            String requete = "select * from Reservation where client = ?";
            PreparedStatement ps = co.prepareStatement(requete);
            ps.setString(1, c.getId_client());
            ps.executeUpdate();
            System.out.println("Voici la liste de vos reservations"+ps);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }




    }

    public static void calculer_stats_utilisateurs() {
        //méthode pour calculer les statistiques des utilisateurs


        /*
        * (a minima le nombre de clients ayant
        des réservations définitives, le nombre de ceux ayant des réservations seulement
        confirmées)
        * panier moyen et répartition temporelle des ventes
        *
        * Le panier moyen c'est l'argent moyen dépensé par un client sur une période de temps données.
        * On peut y ajouter des fonctionnalités comme possibilité de prendre ou non en compte les
        * ventes non réalisées. Aussi avec la dépense moyenne on peut ajouter combien de circuit en
        * moyenne un client à t'il fait sur une période de temps donnée.
        * */
        System.out.println("Quelles statistiques voulez voir ? ");
        System.out.println("1. Le nombre de client ayant des reservations definitives");
        System.out.println("2. Le nombre de client ayant des reservations confirmees mais pas encore payees");
        System.out.println("3. Le prix des paniers payes en moyenne par une personne sur une certaine periode " +
                "et combien de circuits il a reserve");
        System.out.println("4. Voir la repartition des ventes sur une periode");
        Scanner scanner = new Scanner(System.in);
        int choix = 0;

        while (choix < 1 || choix > 4) {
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


    }
}
