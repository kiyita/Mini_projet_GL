package gestionnaire;

import com.mysql.cj.conf.ConnectionUrlParser;
import model.Client;
import model.Personne;
import model.Agent;

import javax.xml.transform.Result;
import java.sql.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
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

    public static Personne connexionGUI(String id_client, String mdp) {
        // Version GUI de la connexion qui prend les paramètres en entrée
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
                
                // Déterminer si c'est un Client (c) ou un Agent (a) selon l'ID
                if (id_client.startsWith("c")) {
                    Client client = new Client(id_client, nom, prenom, adresse, telephone, mdp);
                    return client;
                } else {
                    Agent agent = new Agent(id_client, nom, prenom, adresse, telephone, mdp);
                    return agent;
                }
            } else {
                return null;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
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
                    GestionReservations.supprimer_reservation_impayee(client.getId_client());
                    GestionReservations.verifier_paiement_acomptes(client.getId_client());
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

    public static Personne inscriptionGUI(String nom, String prenom, String adresse, int telephone, String mdp, String type_utilisateur) {
        // Version GUI de l'inscription qui prend les paramètres en entrée
        try {
            Connection conn = GestionBDD.getConnection();
            
            // Chiffrer le mot de passe avant de l'insérer
            String mdp_chiffre = Personne.encrytper(mdp);

            // Générer un nouvel identifiant unique pour la personne
            String id_personne = SystemeComptes.genererIdPersonne(type_utilisateur);

            if (id_personne == null) {
                return null;
            }
            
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

            if (type_utilisateur.equalsIgnoreCase("c")) {
                Client client = new Client(id_personne, nom, prenom, adresse, telephone, mdp);
                return client;
            } else {
                Agent agent = new Agent(id_personne, nom, prenom, adresse, telephone, mdp);
                return agent;
            }
            
        } catch (SQLException e) {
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

    public static void afficher_reservations(Personne p) {
        //méthode pour afficher les réservations d'un utilisateur
        if (p instanceof Client){
            Client c = (Client) p;
            //aller chercher dans la BDD dans la table Reservation toutes les occurences qui ont p pour clienttry {
            try {
                Connection conn = GestionBDD.getConnection();
                String requete = "select * from Reservation where client = ? ;";
                PreparedStatement ps = conn.prepareStatement(requete);
                ps.setString(1, c.getId_client());
                ResultSet rs=ps.executeQuery();

                ArrayList<Integer> reservations_pas_payees = new ArrayList<Integer>();

                ArrayList<String> dico_resultat = new ArrayList<String>();
                while (rs.next()) {
                    int id = rs.getInt("id_reservation");
                    int statut = rs.getInt("statut");
                    int id_circuit = rs.getInt("circuit");
                    int nb_places_reservees = rs.getInt("nb_places_reservees");
                    int reste_a_payer = rs.getInt("montant_restant");
                    if(statut==1){
                        dico_resultat.add("Reservation numero "+id+", circuit numéro "+id_circuit+" : déjà payée. Vous avez réservé " + nb_places_reservees+
                                " places pour ce circuit.\n");
                    }
                    else{
                        reservations_pas_payees.add(id);
                        dico_resultat.add("Reservation numero "+id+", circuit numéro "+id_circuit+" : il reste "+reste_a_payer+" euros a payer. Vous avez réservé "
                                +nb_places_reservees+" places pour ce circuit.\n");
                    }

                }

                System.out.println(dico_resultat);
                if(!reservations_pas_payees.isEmpty()){
                    System.out.println("Voici donc les numéros des réservations que vous n'avez pas payé.\n" +
                            reservations_pas_payees +
                            "\nVoulez vous les payer maintenant ? \n" +
                            "Si oui entrez le numéro de la réservation que vous voulez payer.\n" +
                            "Si non, entrez 0.");

                    Scanner scanner = new Scanner(System.in);
                    int id_reserv = -1;

                    while (id_reserv!=0 && !reservations_pas_payees.contains(id_reserv)) {
                        if (scanner.hasNextInt()) {
                            id_reserv = scanner.nextInt();
                        } else {
                            scanner.nextLine();
                            System.out.println("Entrée invalide. Veuillez entrer un nombre.");
                        }
                    }
                    if(id_reserv!=0){
                        GestionReservations.paiement_restant(id_reserv);
                    }


                }
            }
            catch (SQLException e) {
                System.out.println("Erreur  : "+ e.getMessage());
            }
        }
        else{
            System.out.println("Vous n'etes pas un client mais un Agent, vous n'etes pas cense pouvoir arriver la ");
        }

    }



    public static int mois() {
        System.out.println("Vous devez entrer le mois puis l'année dont vous voulez voir le nombre de personne qui " +
                "ont des réservations complètement payées.\n  " +
                "~ Mettez 0 pour le mois et l'année et vous aurez l'information depuis la création du site \n /!\\ (impossible pour la stat de repartion des ventes, choix 5)\n" +
                "~ Mettez 0 uniquement pour le mois pour avoir l'information sur une année choisie \n /!\\ (impossible pour la stat de repartion des ventes, choix 5) \n \n ");

        Scanner scanner2 = new Scanner(System.in);
        int mois = -1;


        System.out.println("Entrez le numéro du mois : ");
        while (mois < 0 || mois > 12) {
            if (scanner2.hasNextInt()) {
                mois = scanner2.nextInt();
            } else {
                scanner2.nextLine();
                System.out.println("Entrée invalide. Veuillez entrer un nombre.");
            }
        }

        System.out.println("Mois choisi : " + mois);
        return mois;
    }

    public static int annee(int mois){

        System.out.println("Entrez l'année : ");

        Scanner scanner3=new Scanner(System.in);
        int annee=-1;

        while (annee < 0) {
            if (scanner3.hasNextInt()) {
                annee = scanner3.nextInt();
                if(mois !=0 && annee==0){
                    annee =-1;
                    System.out.println("Vous ne pouvez pas sélectionner 0 pour l'année san avoir mis 0 pour le mois");
                }
            }
            else {
                scanner3.nextLine();
                System.out.println("Entrée invalide. Veuillez entrer un nombre.");
            }
        }

        return annee;
    }


    public static void redemander_stats_ou_pas(){
        System.out.println("Souhaitez-vous revoir d'autres statistiques ? (Y/N)");

        Scanner scanner = new Scanner(System.in);
        String choix = "Zehahahahahaha";
        while (!choix.equals("Y") && !choix.equals("y") && !choix.equals("N") && !choix.equals("n") && !choix.equals("O") && !choix.equals("oui") && !choix.equals("non")) {
            System.out.print("Votre choix: ");
            if (scanner.hasNextLine()) {
                choix = scanner.nextLine();
                if (!choix.equals("Y") && !choix.equals("y") && !choix.equals("N") && !choix.equals("n") && !choix.equals("O") && !choix.equals("oui") && !choix.equals("non")) {
                    System.out.println("Choix invalide. Veuillez répondre par oui ou par non");
                }
            }
        }
        if (choix.equals("Y") || choix.equals("O") || choix.equals("oui") || choix.equals("y")){
            calculer_stats_utilisateurs();
        }
    }



    public static void calculer_stats_utilisateurs() {
        //méthode pour calculer les statistiques des utilisateurs


        //on recupere la connexion a la bdd

        try{
            //connection a la base de données
            Connection conn = GestionBDD.getConnection();
            System.out.println("Quelles informations voulez vous avoir ?\n" +
                    "1. Nombre de personne qui ont des réservations complètement payées sur un mois choisi ou depuis le début\n" +
                    "2. Parmi les réservations qui sont actuellement en cours, combien sont complètement payées\n" +
                    "3. Le prix moyen qu'a dépensé un client sur un mois donné ou depuis le début\n" +
                    "4. Le nombre de circuit qu'un client achète sur un mois donné ou depuis le début\n"+
                    "5. La répartition des ventes sur un mois\n");

            Scanner scanner = new Scanner(System.in);
            int choix = -1;
            while (choix < 1 || choix > 5) {
                System.out.print("Votre choix: ");
                if (scanner.hasNextInt()) {
                    choix = scanner.nextInt();
                    if (choix < 1 || choix > 5) {
                        System.out.println("Choix invalide. Veuillez entrer un nombre entre 1 et 6.");
                    }
                } else {
                    scanner.nextLine();
                    System.out.println("Entrée invalide. Veuillez entrer un nombre.");
                }
            }

            if (choix ==1){
                //affichage du nombre de personnes avec des réservations payées complètement

                int mois=mois();
                int annee =annee(mois);

                int nb_reservations_payees=0;
                int nb_reservations=0;

                if(mois ==0 && annee ==0){
                    //si on veut l'information depuis la creation du site
                    String requete1 = "select count(*) from Reservation where statut =  1 ;";
                    PreparedStatement ps1 = conn.prepareStatement(requete1);
                    ResultSet rs1 = ps1.executeQuery();
                    rs1.next();
                    nb_reservations_payees=rs1.getInt(1);

                    String requete2 = "select count(*) from Reservation ;";
                    PreparedStatement ps2 = conn.prepareStatement(requete2);
                    ResultSet rs2= ps2.executeQuery();
                    rs2.next();
                    nb_reservations=rs2.getInt(1);
                    System.out.println("Depuis la création du site :");

                    //nombre de reservations qui sont actuellement en cours et X sont payées compeltement et  Y sont pas compeltemetn payee


                }
                else if(mois != 0 && annee != 0){
                    //on veut une information sur 1 mois precis
                    String requete1 = "select count(*) from Reservation where statut =  1 and MONTH(date_reservation)=? and YEAR(date_reservation)=?;";
                    PreparedStatement ps1 = conn.prepareStatement(requete1);
                    ps1.setInt(1,mois);
                    ps1.setInt(2,annee);
                    ResultSet rs1 = ps1.executeQuery();
                    rs1.next();
                    nb_reservations_payees=rs1.getInt(1);

                    String requete2 = "select count(*) from Reservation where MONTH(date_reservation)=? and YEAR(date_reservation)=?;";
                    PreparedStatement ps2 = conn.prepareStatement(requete2);
                    ps2.setInt(1,mois);
                    ps2.setInt(2,annee);
                    ResultSet rs2= ps2.executeQuery();
                    rs2.next();
                    nb_reservations=rs2.getInt(1);


                    //nombre de reservations qui sont actuellement en cours et X sont payées compeltement et  Y sont pas compeltemetn payee
                    System.out.println("\n \n Pendant le mois "+mois+'/'+annee+" : ");

                }
                else{
                    //on regarde une annee precise mais pas de mois particulier

                    //on veut une information sur 1 mois precis
                    String requete1 = "select count(*) from Reservation where statut =  1 and YEAR(date_reservation)=?;";
                    PreparedStatement ps1 = conn.prepareStatement(requete1);
                    ps1.setInt(1,annee);
                    ResultSet rs1 = ps1.executeQuery();
                    rs1.next();
                    nb_reservations_payees=rs1.getInt(1);

                    String requete2 = "select count(*) from Reservation where YEAR(date_reservation)=?;";
                    PreparedStatement ps2 = conn.prepareStatement(requete2);
                    ps2.setInt(1,annee);
                    ResultSet rs2= ps2.executeQuery();
                    rs2.next();
                    nb_reservations=rs2.getInt(1);


                    //nombre de reservations qui sont actuellement en cours et X sont payées compeltement et  Y sont pas compeltemetn payee
                    System.out.println("\n \n Pendant l'année "+annee+" : ");
                }


                if(nb_reservations_payees==1){
                    System.out.println("1 reservation est définitive à ce jour sur "+nb_reservations+" réservations au total");
                }
                else if(nb_reservations_payees==0){
                    System.out.println("Aucune réservation n'est définitive à ce jour sur "+nb_reservations+" réservations au total");
                }
                else{
                    System.out.println(nb_reservations_payees+" reservations sont définitives à ce jour sur "+nb_reservations+" réservations au total");
                }

                redemander_stats_ou_pas();

            }
            else if(choix == 2) {
                // on veut voir, parmi les reservations actuellement en cours, combien sont completement payees
                /*
                select count(*) from reservation join circuit on reservation.circuit = circuit.id_circuit where statut=0 and date_arrivee > now() and date_depart>now();
                select client,prenom,nom from reservation join circuit on reservation.circuit = circuit.id_circuit join personne on reservation.client = personne.id_personne where statut=0 and date_arrivee > now() and date_depart>now();

                 */


                String requete7 = "select count(*) from reservation join circuit on reservation.circuit = circuit.id_circuit where statut=0 and date_depart>=now();";
                PreparedStatement ps7 = conn.prepareStatement(requete7);
                ResultSet rs7=ps7.executeQuery();
                rs7.next();
                int nb_reservations_pas_payees=rs7.getInt(1);
                System.out.println("Pour des circuits qui n'ont pas encore eu lieu ou qui commencent aujourd'hui, il y a "+ nb_reservations_pas_payees+" réservations qui ne sont pas payées.");


                String requete8 = "select count(*) from reservation join circuit on reservation.circuit = circuit.id_circuit where statut=0 and date_depart>=now();";
                PreparedStatement ps8 = conn.prepareStatement(requete8);
                ResultSet rs8=ps8.executeQuery();
                rs8.next();

                ArrayList<String> liste_resultat = new ArrayList<>();
                while (rs8.next()) {
                    String id = rs8.getString("id_personne");
                    String prenom = rs8.getString("prenom");
                    String nom = rs8.getString("nom");
                    liste_resultat.add("numero client : " +id + " : "+prenom+nom+"\n");
                }

                System.out.println(liste_resultat);

                redemander_stats_ou_pas();


            }
            else if(choix == 3){
                // on veut voir combien paye en moyenne une personne

                int mois=mois();
                int annee=annee(mois);


                float moyenne_payee_par_personne =(float)0;
                if(mois==0 && annee ==0){
                    //depuis le debut de la creation du site

                    String requete4 = "select sum(prix_personne)/(select count(*) from Personne) from reservation join circuit on reservation.circuit = circuit.id_circuit;";
                    PreparedStatement ps4 = conn.prepareStatement(requete4);
                    ResultSet rs4=ps4.executeQuery();
                    rs4.next();
                    moyenne_payee_par_personne=rs4.getFloat(1);
                    System.out.println("Depuis la création du site :");


                }
                else if(mois==0 && annee !=0){
                    //si on veut sur une annee complete
                    String requete4 = "select sum(prix_personne)/(select count(*) from Personne) from reservation join circuit on reservation.circuit = circuit.id_circuit and year(date_reservation)=?;";
                    PreparedStatement ps4 = conn.prepareStatement(requete4);
                    ps4.setInt(1,annee);
                    ResultSet rs4=ps4.executeQuery();
                    rs4.next();
                    moyenne_payee_par_personne=rs4.getFloat(1);
                    System.out.println("\n \n Pendant l'année "+annee+" : ");

                }
                else{
                    //on regarde mois et annee precisement
                    String requete4 = "select sum(prix_personne)/(select count(*) from Personne) from reservation join circuit on reservation.circuit = circuit.id_circuit and year(date_reservation)=? and month(date_reservation)=?;";
                    PreparedStatement ps4 = conn.prepareStatement(requete4);
                    ps4.setInt(1,annee);
                    ps4.setInt(2,mois);
                    ResultSet rs4=ps4.executeQuery();
                    rs4.next();
                    moyenne_payee_par_personne=rs4.getFloat(1);
                    System.out.println("\n \n Pendant le mois "+mois+'/'+annee+" : ");
                }

                System.out.println("La moyenne payée par un client est : "+ moyenne_payee_par_personne);

                redemander_stats_ou_pas();
            }
            else if (choix==4){
                //Le nombre de circuit qu'un client achète sur un mois donné ou depuis le début

                int mois=mois();
                int annee=annee(mois);


                float moyenne_nb_circuit_paye =(float) 0;
                if(mois==0 && annee ==0){
                    //depuis le debut de la creation du site

                    String requete5 = "select avg(nb_circuit) as moyenne from (select count(circuit) as nb_circuit from reservation group by client) as sous_requete;";
                    PreparedStatement ps5 = conn.prepareStatement(requete5);
                    ResultSet rs5=ps5.executeQuery();
                    rs5.next();
                    moyenne_nb_circuit_paye =rs5.getFloat(1);

                    System.out.println("Depuis la création du site :");


                }
                else if(mois==0 && annee !=0){
                    //si on veut sur une annee complete
                    String requete5 = "select avg(nb_circuit) as moyenne from (select count(circuit) as nb_circuit from reservation where year(date_reservation)=? group by client) as sous_requete;";
                    PreparedStatement ps5 = conn.prepareStatement(requete5);
                    ps5.setInt(1,annee);
                    ResultSet rs5=ps5.executeQuery();
                    rs5.next();
                    moyenne_nb_circuit_paye =rs5.getFloat(1);
                    System.out.println("\n \n Pendant l'année "+annee+" : ");
                }
                else{
                    //on regarde mois et annee precisement
                    String requete5 = "select avg(nb_circuit) as moyenne from (select count(circuit) as nb_circuit from reservation where month(date_reservation)=? and year(date_reservation)=? group by client) as sous_requete;";
                    PreparedStatement ps5 = conn.prepareStatement(requete5);
                    ps5.setInt(1,mois);
                    ps5.setInt(2,annee);
                    ResultSet rs5=ps5.executeQuery();
                    rs5.next();
                    moyenne_nb_circuit_paye =rs5.getFloat(1);
                    System.out.println("\n \n Pendant le mois "+mois+'/'+annee+" : ");

                }

                System.out.println("En moyenne, une personne commande  "+moyenne_nb_circuit_paye + " circuits");

                redemander_stats_ou_pas();

            }
            else if(choix==5){
                //5. La répartition des ventes sur un mois
                int mois=mois();
                int annee=annee(mois);
                while(mois ==0 || annee ==0){
                    System.out.println("Dans ce cas précis, vous ne pouvez pas choisir 0 pour mois ou annee");
                    mois=mois();
                    annee=annee(mois);
                }

                String annee_str= Integer.toString(annee) ;
                String mois_str = Integer.toString(mois) ;
                String date_debut=annee_str+'-'+mois_str+"-01";
                String date_fin="";
                if(mois==1 || mois==3 || mois==5 || mois==7 || mois==8 || mois==10 || mois==12){
                    date_fin=annee_str+'-'+mois_str+"-31";
                }
                else if(mois==2){
                    //les annees bisextiles nexistent pas
                    date_fin=annee_str+'-'+mois_str+"-28";
                }
                else{
                    date_fin=annee_str+'-'+mois_str+"-30";
                }
                // System.out.print("Debut : "+ date_debut+"\n fin : "+date_fin);



                //Voir la repartition des ventes sur un mois choisi
                String requete6 = "SELECT date_reservation, nb_places_reservees, id_circuit FROM Reservation JOIN Circuit ON"
                        +" reservation.circuit = circuit.id_circuit WHERE date_reservation BETWEEN ? AND ?  "
                        + "order BY date_reservation ;";
                PreparedStatement ps6 = conn.prepareStatement(requete6);
                ps6.setString(1,date_debut);
                ps6.setString(2,date_fin);
                ResultSet rs6=ps6.executeQuery();

                ArrayList<String> liste_resultat = new ArrayList<>();
                while (rs6.next()) {
                    int id = rs6.getInt("id_circuit");
                    Date date_reservation = rs6.getDate("date_reservation");
                    int nb_places_reservees = rs6.getInt("nb_places_reservees");
                    liste_resultat.add(date_reservation + " : "+nb_places_reservees+
                            " place/s a/ont été réservée/s sur le circuit numéro "+ id+"\n");

                }

                System.out.println(liste_resultat);

                redemander_stats_ou_pas();

            }
            else{
                System.out.println("Il est normalement impossible d'arriver dans ce cas puisque toutes les valeurs que " +
                        "peut prendre la variable choix ont été testees");
            }



        }catch (SQLException e) {
            System.out.println("Erreur lors de la connection ou des requetes SQL  "+e.getMessage());
        }




    }
}
