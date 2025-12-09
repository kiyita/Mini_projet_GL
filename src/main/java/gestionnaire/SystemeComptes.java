package gestionnaire;

import model.Client;
import model.Personne;
import model.Agent;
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
                
                System.out.println("Connexion réussie pour: " + id_client);
                
                // Déterminer si c'est un Client (C) ou un Agent (A) selon l'ID
                if (id_client.startsWith("c")) {
                    Client client = new Client(id_client, nom, prenom, adresse, telephone, mdp);
                    return client;
                } else {
                    Agent agent = new Agent(id_client, nom, prenom, adresse, telephone, mdp);
                    return agent;
                }
            } else {
                System.out.println("Erreur : identifiant ou mot de passe incorrect");
                return null;
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur lors de la connexion à la base de données");
            return null;
        }
        
    }

    public static String genererIdPersonne(String type_utilisateur) {
        //méthode pour générer un identifiant unique pour chaque utilisateur
        try {
            Connection conn = GestionBDD.getConnection();
            
            // Déterminer la lettre en fonction du type d'utilisateur
            String lettre = type_utilisateur.equalsIgnoreCase("c") ? "c" : "a";
            
            // Récupérer l'ID le plus haut indépendamment de la lettre
            String query = "SELECT id_personne FROM personne ORDER BY CAST(SUBSTRING(id_personne, 2) AS UNSIGNED) DESC LIMIT 1";
            PreparedStatement stmt = conn.prepareStatement(query);
            
            ResultSet rs = stmt.executeQuery();
            
            int maxNumber = 100; // Numéro de départ si aucun ID n'existe
            
            if (rs.next()) {
                String lastId = rs.getString("id_personne");
                // Extraire la partie numérique et ajouter 1
                String numberPart = lastId.substring(1); // Supprimer la lettre
                maxNumber = Integer.parseInt(numberPart) + 1;
            }
            
            return lettre + maxNumber;
            
        } 
        catch (SQLException e) {
            System.out.println("Erreur lors de la génération de l'identifiant");
            return null;
        }
    }

    public static Personne inscription() {
        //méthode pour la création de compte utilisateur
        System.out.println("Entrez votre nom :");
        String nom = new java.util.Scanner(System.in).nextLine();

        System.out.println("Entrez votre prenom :");
        String prenom = new java.util.Scanner(System.in).nextLine();

        System.out.println("Entrez votre adresse :");
        String adresse = new java.util.Scanner(System.in).nextLine();

        System.out.println("Entrez votre téléphone :");
        int telephone = Integer.parseInt(new java.util.Scanner(System.in).nextLine());

        System.out.println("Entrez un mot de passe :");
        String mdp = new java.util.Scanner(System.in).nextLine();

        System.out.println("Etes vous un client ou un agent ? (c/a)");
        String type_utilisateur = new java.util.Scanner(System.in).nextLine();
        
        try {
            Connection conn = GestionBDD.getConnection();
            
            // Chiffrer le mot de passe avant de l'insérer
            String mdp_chiffre = Personne.encrytper(mdp);

            // Générer un nouvel identifiant unique pour la personne
            String id_personne = SystemeComptes.genererIdPersonne(type_utilisateur);

            if (id_personne == null) {
                System.out.println("Erreur : impossible de générer un identifiant");
                return null;
            }
            System.out.println("Votre identifiant généré est : " + id_personne);
            
            // Requête pour insérer le nouvel utilisateur
            String query = "INSERT INTO personne (id_personne, nom, prenom, adresse, telephone, mot_de_passe) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, id_personne);
            stmt.setString(2, nom);
            stmt.setString(3, prenom);
            stmt.setString(4, adresse);
            stmt.setInt(5, telephone);
            stmt.setString(6, mdp_chiffre);
            
            stmt.executeUpdate();
            System.out.println("Inscription réussie pour: " + prenom + " " + nom);
            System.out.println("Votre identifiant est: " + id_personne);
            
            
            if (type_utilisateur.equalsIgnoreCase("c")) {
                // Créer et retourner un objet Client
                Client client = new Client(id_personne, nom, prenom, adresse, telephone, mdp);
                return client;
            } 
            else {
                // Créer et retourner un objet Agent
                Agent agent = new Agent(id_personne, nom, prenom, adresse, telephone, mdp);
                return agent;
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
/* 
    public static void afficher_reservations(Client c) {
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
            System.out.println("Erreur lors de la connexion à la base de données");
            return null;
        }
    }
        */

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
