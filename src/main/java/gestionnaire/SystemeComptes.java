package gestionnaire;

import model.Client;
import model.Personne;
import model.Client;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
        
        try {
            Connection conn = GestionBDD.getConnection();
            
            // Chiffrer le mot de passe avant la comparaison
            String mdp_chiffre = Personne.encrytper(mdp);
            System.out.println("Mot de passe chiffré: " + mdp_chiffre);
            
            // Requête pour vérifier l'identifiant et le mot de passe
            String query = "SELECT id_personne, nom, prenom, adresse, telephone, mot_de_passe FROM personne WHERE id_personne = ? AND mot_de_passe = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, id_client);
            stmt.setString(2, mdp_chiffre);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // Les identifiants sont valides
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");
                String adresse = rs.getString("adresse");
                int telephone = rs.getInt("telephone");
                String mot_de_passe = rs.getString("mot_de_passe");
                System.out.println("Connexion réussie pour: " + id_client);
                
                // Créer et retourner un objet Client
                Client client = new Client(id_client, nom, prenom, adresse, telephone, mdp);
                return client;
            } else {
                System.out.println("Erreur : identifiant ou mot de passe incorrect");
                return null;
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur lors de la connexion à la base de données");
            e.printStackTrace();
            return null;
        }
        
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

        System.out.println("Etes vous un client ou un agent ? (C/A)");
        String type_utilisateur = new java.util.Scanner(System.in).nextLine();
        
        try {
            Connection conn = GestionBDD.getConnection();
            
            // Chiffrer le mot de passe avant de l'insérer
            String mdp_chiffre = Personne.encrytper(mdp);
            System.out.println("Mot de passe chiffré: " + mdp_chiffre);
            
            // Requête pour insérer le nouvel utilisateur
            String query = "INSERT INTO personne (id_personne, nom, prenom, email, adresse, telephone, mot_de_passe) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, nom);
            stmt.setString(2, prenom);
            stmt.setString(3, email);
            stmt.setString(4, adresse);
            stmt.setString(5, telephone);
            stmt.setString(6, mdp_chiffre);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // Les identifiants sont valides
                String new_nom = rs.getString("nom");
                String new_prenom = rs.getString("prenom");
                String new_adresse = rs.getString("adresse");
                int new_telephone = rs.getInt("telephone");
                String new_mot_de_passe = rs.getString("mot_de_passe");
                
                // Créer et retourner un objet Client
                Client client = new Client(id_client, nom, prenom, adresse, telephone, mdp);
                return client;
            } else {
                System.out.println("Erreur : identifiant ou mot de passe incorrect");
                return null;
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur lors de la connexion à la base de données");
            e.printStackTrace();
            return null;
        }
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
