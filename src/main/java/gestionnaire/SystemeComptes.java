package gestionnaire;

import model.Client;
import model.Personne;
import model.Agent;

import java.sql.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.JFrame;

/**
 * Classe permettant de gérer les comptes, comme l'inscription, la connexion, la déconnexion et la vue des
 * statistiques
 */
public class SystemeComptes {



    //METHODES


    /**
     * Permet à un utilisateur qui existe déjà dans la base de données de se connecter à l'application
      * @param id_client identifiant de l'utilisateur qui veut se connecter
     * @param mdp mot de passe de l'utilisateur qui veut se connecter
     * @param conn connexion à la base de données
     * @return l'objet Personne correspondant à l'utilisateur qui s'est connecté
     */
    public static Personne connexionGUI(String id_client, String mdp,Connection conn) {
        // version GUI de la connexion
        try {
            

            
            // chiffrer le mot de passe avant la comparaison
            String mdp_chiffre = Personne.encrytper(mdp);
            
            // requête pour vérifier l'identifiant et le mot de passe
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

    /**
     * Permet de générer un identifiant pour un nouvel utilisateur, il commencera par a pour un agent
     * et par c pour un client, le chiffre qui vient ensuite sera calculé par rapport au récédent (ordre croissant)
     * @param type_utilisateur premiere lettre de l'identifiant de l'utilisateur : a ou c
     * @param conn connexion à la base de données
     * @return identifiant complet de l'utilisateur
     */
    public static String genererIdPersonne(String type_utilisateur,Connection conn) {
        //méthode pour générer un identifiant unique pour chaque utilisateur
        try {

            // déterminer la lettre en fonction du type d'utilisateur
            String lettre = type_utilisateur.equalsIgnoreCase("c") ? "c" : "a";

            // récupérer l'id le plus haut indépendamment de la lettre
            String query = "SELECT id_personne FROM personne ORDER BY CAST(SUBSTRING(id_personne, 2) AS UNSIGNED) DESC LIMIT 1";
            PreparedStatement stmt = conn.prepareStatement(query);

            ResultSet rs = stmt.executeQuery();

            int maxNumber = 1; // num de départ si aucun ID n'existe

            if (rs.next()) {
                String lastId = rs.getString("id_personne");
                // extraire la partie numérique et ajouter 1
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


    /**
     * Permet la déconnexion (fonction décorative)
     * @return vrai
     */
    public static boolean deconnexionGUI() {
        //réinitialise la connexion en gros
        return true;
    }

    /**
     * Permet d'accéder à toutes les réservations qu'un client a faites
     * @param id_client identifiant du client
     * @param conn connexion à la base de données
     * @return liste de toutes les réservations que le client a faites
     */
    public static ArrayList<model.Reservation> afficherReservationsGUI(String id_client,Connection conn) {
        ArrayList<model.Reservation> reservations = new ArrayList<>();
        try {

            String query = "SELECT r.id_reservation, r.client, r.circuit, r.date_reservation, r.statut, " +
                          "c.id_circuit, c.ville_depart, c.ville_arrivee, c.date_depart, c.prix_personne " +
                          "FROM reservation r " +
                          "JOIN circuit c ON r.circuit = c.id_circuit " +
                          "WHERE r.client = ? AND DATE(c.date_depart) >= DATE_ADD(CURDATE(), INTERVAL 1 DAY) " +
                          "ORDER BY c.date_depart ASC";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, id_client);

            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id_reservation = rs.getInt("id_reservation");
                String id_circuit_str = rs.getString("circuit");
                java.time.LocalDate date_reservation = rs.getDate("date_reservation").toLocalDate();
                boolean statut = rs.getBoolean("statut");

                // récup les infos du circuit
                String ville_depart = rs.getString("ville_depart");
                String ville_arrivee = rs.getString("ville_arrivee");
                java.time.LocalDateTime date_depart = rs.getTimestamp("date_depart").toLocalDateTime();
                int prix_personne = rs.getInt("prix_personne");

                // créer l'objet Reservation pour pouvoir l'afficher
                model.Ville v_depart = new model.Ville(ville_depart);
                model.Ville v_arrivee = new model.Ville(ville_arrivee);
                model.Circuit circuit = new model.Circuit(Integer.parseInt(id_circuit_str), v_depart, v_arrivee, 0, new ArrayList<>(), date_depart, date_depart, prix_personne);

                // créer un Client minimal pour la Reservation
                model.Client client = new model.Client(id_client, "", "", "", 0, "");
                model.Reservation reservation = new model.Reservation(id_reservation, statut, circuit, client, date_reservation);
                reservations.add(reservation);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reservations;
    }

    /**
     * Permet à un nouvel utilisateur de s'inscrire sur l'application et donc d'enregistrer ses paramètres
     *  dans la base de données, connecte l'utilisateur quand il s'est inscrit
     * @param nom nom de l'utilisateur
     * @param prenom prénom de l'utilisateur
     * @param adresse adresse physique de l'utilisateur
     * @param telephone numéro de téléphone ed l'utilisateur
     * @param mdp mot de passe de l'utilisateur (sera enregistré encrypté)
     * @param type_utilisateur type d'utilisateur : agent a ou client c
     * @param conn connexion à la base de données
     * @return l'objet Personne correspondant à la personne qui s'est inscrite
     */
    public static Personne inscriptionGUI(String nom, String prenom, String adresse, int telephone, String mdp, String type_utilisateur,Connection conn) {
        // GUI de l'inscription qui prend les paramètres en entrée
        try {

            // chiffrer le mot de passe avant de l'insérer
            String mdp_chiffre = Personne.encrytper(mdp);

            // générer un nouvel identifiant unique pour la personne
            String id_personne = SystemeComptes.genererIdPersonne(type_utilisateur,conn);

            if (id_personne == null) {
                return null;
            }
            
            // requête pour insérer le nouvel utilisateur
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

    /**
     * Permet de faire matcher une entrée utilisateur à un mois existant (entre 1 et 12)
     * @param mois valeur entrée par l'utilisateur censé représenter un mois
     * @return l'entier correspondant au mois entré, -1 si l'entrée ne correspond pas à un mois réel, 0 si on veut voir la statistique sur une année entière
     */
    public static int mois_en_entier(String mois){
        try {
            int mois_entier = Integer.parseInt(mois);
            if (mois_entier < 0 || mois_entier > 12) {
                return -1;
            }
            else{
                return mois_entier;
            }
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Permet de demander à l'utilisateur de choisir le mois dont il veut voir les statistiques et d'indiquer
     * si une erreur a eu lieu
     * @param parent fenêtre d'affichage Swing
     * @return mois demandé par l'utilisateur, 0 si l'utilisateur veut voir la stat sur une année
     */
    public static int moisGUI(javax.swing.JFrame parent) {
        String message = "Entrez le numéro du mois (0-12):\n\n" +
                "~ Mettez 0 pour le mois et l'année et vous aurez l'information depuis la création du site\n" +
                "~ Mettez 0 uniquement pour le mois pour avoir l'information sur une année choisie\n" +
                "/!\\ (0 impossible pour la répartition des ventes)";

        int mois = -1;
        while (mois < 0 || mois > 12) {
            String input = javax.swing.JOptionPane.showInputDialog(parent, message, "Sélection du mois");
            if (input == null) return -1; // Annulation
            mois = mois_en_entier(input);
            if(mois!=-1){
                return mois;
            }else{
                javax.swing.JOptionPane.showMessageDialog(parent, "Veuillez entrer un nombre entre 0 et 12", "Erreur", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }

        return mois;
    }

    /**
     * Permet de faire matcher une entrée utilisateur à une année existante
     * @param annee valeur entrée par l'utilisateur censée représenter une année
     * @param mois mois qui a été choisi préalablement
     * @return l'année demandée, -1 si elle est négative, -2 si l'utilisateur a mis 0 pour l'année et pas le mois, -3 si ce n'est pas un chiffre, 0 si la personne veut la stat depuis le début de création de l'appli
     */
    public static int annee_en_entier(String annee,int mois){
        try {
            int annee_entier = Integer.parseInt(annee);
            if (annee_entier < 0) {
                return -1;
            }
            else if (mois != 0 && annee_entier == 0) {
                return -2;
            }
            else{
                return annee_entier;
            }
        } catch (NumberFormatException e) {
            return -3;
        }
    }


    /**
     * Permet de demander à l'utilisateur de choisir l'année dont il veut voir les statistiques et indique
     * si l'entrée de l'utilisateur est invalide
     * @param parent fenêtre d'affichage Swing
     * @param mois mos préalablement entré par l'utilisateur
     * @return l'année demandée, 0 si l'utilisateur veut voir la statistique depuis la création de l'appli, -1 en cas d'erreur
     */
    public static int anneeGUI(javax.swing.JFrame parent, int mois) {
        String message = "Entrez l'année:";
        int annee = -1;

        while (annee < 0) {
            String input = javax.swing.JOptionPane.showInputDialog(parent, message, "Sélection de l'année");
            if (input == null) return -1; // Annulation
            annee=annee_en_entier(input,mois);

            if(annee==-1){
                javax.swing.JOptionPane.showMessageDialog(parent, "L'année doit être positive, Yuumi Tour n'existait pas en Rome Antique ;)", "Erreur", javax.swing.JOptionPane.ERROR_MESSAGE);
            }else if (annee==-2) {
                javax.swing.JOptionPane.showMessageDialog(parent, "Vous ne pouvez pas sélectionner 0 pour l'année sans avoir mis 0 pour le mois", "Erreur", javax.swing.JOptionPane.ERROR_MESSAGE);
                annee=-1;
            }else if( annee==-3){
                javax.swing.JOptionPane.showMessageDialog(parent, "Entrée invalide. Veuillez entrer un nombre.", "Erreur", javax.swing.JOptionPane.ERROR_MESSAGE);
                annee=-1;
            }
        }

        return annee;
    }


    /**
     * Permet de calculer toutes les réservations qui ont été payées entièrement sur une période donnée
     * si le mois et l'année choisis sont à 0 alors c'est depuis la création de l'application, si seul el
     * mois vaut 0 alors on regarde sur une année entière
     * @param resultat pour stocker le résultat de la requête
     * @param parent fenêtre d'affichage Swing
     * @param conn connexion à la base de données
     * @return résultat de la requête sous la forme d'une phrase
     * @throws SQLException génère une exception en cas d'erreur avec la base de données
     */
    public static StringBuilder reservations_payees(StringBuilder resultat, JFrame parent, Connection conn) throws SQLException{
        int mois = moisGUI(parent);
        if (mois == -1) return null;

        int annee = anneeGUI(parent, mois);
        if (annee == -1) return null;

        int nb_reservations_payees = 0;
        int nb_reservations = 0;
        String periode = "";

        if (mois == 0 && annee == 0) {
            String requete1 = "select count(*) from reservation where statut = 1;";
            PreparedStatement ps1 = conn.prepareStatement(requete1);
            ResultSet rs1 = ps1.executeQuery();
            rs1.next();
            nb_reservations_payees = rs1.getInt(1);

            String requete2 = "select count(*) from reservation;";
            PreparedStatement ps2 = conn.prepareStatement(requete2);
            ResultSet rs2 = ps2.executeQuery();
            rs2.next();
            nb_reservations = rs2.getInt(1);
            periode = "Depuis la création du site";

        } else if (mois != 0 && annee != 0) {
            String requete1 = "select count(*) from reservation where statut = 1 and MONTH(date_reservation)=? and YEAR(date_reservation)=?;";
            PreparedStatement ps1 = conn.prepareStatement(requete1);
            ps1.setInt(1, mois);
            ps1.setInt(2, annee);
            ResultSet rs1 = ps1.executeQuery();
            rs1.next();
            nb_reservations_payees = rs1.getInt(1);

            String requete2 = "select count(*) from reservation where MONTH(date_reservation)=? and YEAR(date_reservation)=?;";
            PreparedStatement ps2 = conn.prepareStatement(requete2);
            ps2.setInt(1, mois);
            ps2.setInt(2, annee);
            ResultSet rs2 = ps2.executeQuery();
            rs2.next();
            nb_reservations = rs2.getInt(1);
            periode = "Pendant le mois " + mois + "/" + annee;

        } else {
            String requete1 = "select count(*) from reservation where statut = 1 and YEAR(date_reservation)=?;";
            PreparedStatement ps1 = conn.prepareStatement(requete1);
            ps1.setInt(1, annee);
            ResultSet rs1 = ps1.executeQuery();
            rs1.next();
            nb_reservations_payees = rs1.getInt(1);

            String requete2 = "select count(*) from reservation where YEAR(date_reservation)=?;";
            PreparedStatement ps2 = conn.prepareStatement(requete2);
            ps2.setInt(1, annee);
            ResultSet rs2 = ps2.executeQuery();
            rs2.next();
            nb_reservations = rs2.getInt(1);
            periode = "Pendant l'année " + annee;
        }

        resultat.append(periode).append(":\n\n");
        if (nb_reservations_payees == 1) {
            resultat.append("1 réservation est définitive à ce jour sur ").append(nb_reservations).append(" réservations au total");
        } else if (nb_reservations_payees == 0) {
            resultat.append("Aucune réservation n'est définitive à ce jour sur ").append(nb_reservations).append(" réservations au total");
        } else {
            resultat.append(nb_reservations_payees).append(" réservations sont définitives à ce jour sur ").append(nb_reservations).append(" réservations au total");
        }
        return resultat;
    }

    /**
     Permet de calculer toutes les réservations qui n'ont été payées entièrement actuellement
     * @param resultat pour stocker le résultat de la requête
     * @param conn connexion à la base de données
     * @return résultat de la requête sous la forme d'une phrase
     * @throws SQLException génère une exception en cas d'erreur avec la base de données
     */
    public static StringBuilder resa_pas_payees_en_cours(StringBuilder resultat, Connection conn) throws SQLException{
        String requete = "select count(*) from reservation join circuit on reservation.circuit = circuit.id_circuit where statut=0 and date_depart>=now();";
        PreparedStatement ps = conn.prepareStatement(requete);
        ResultSet rs = ps.executeQuery();
        rs.next();
        int nb_reservations_pas_payees = rs.getInt(1);

        resultat.append("Réservations non payées en cours:\n\n");
        resultat.append("Pour des circuits qui n'ont pas encore eu lieu ou qui commencent aujourd'hui,\n");
        resultat.append("il y a ").append(nb_reservations_pas_payees).append(" réservations qui ne sont pas payées.");
        return resultat;
    }


    /**
     Permet de calculer la dépense moyenne effetuée par personne sur une période donnée
     * si le mois et l'année choisis sont à 0 alors c'est depuis la création de l'application, si seul el
     * mois vaut 0 alors on regarde sur une année entière
     * @param resultat pour stocker le résultat de la requête
     * @param parent fenêtre d'affichage Swing
     * @param conn connexion à la base de données
     * @return résultat de la requête sous la forme d'une phrase
     * @throws SQLException génère une exception en cas d'erreur avec la base de données
     */
    public static StringBuilder depense_moyenne(StringBuilder resultat, JFrame parent, Connection conn) throws SQLException{
        int mois = moisGUI(parent);
        if (mois == -1) return null;

        int annee = anneeGUI(parent, mois);
        if (annee == -1) return null;

        float moyenne_payee = 0;
        String periode = "";

        if (mois == 0 && annee == 0) {
            String requete = "select sum(prix_personne)/(select count(*) from personne) from reservation join circuit on reservation.circuit = circuit.id_circuit;";
            PreparedStatement ps = conn.prepareStatement(requete);
            ResultSet rs = ps.executeQuery();
            rs.next();
            moyenne_payee = rs.getFloat(1);
            periode = "Depuis la création du site";

        } else if (mois == 0 && annee != 0) {
            String requete = "select sum(prix_personne)/(select count(*) from personne) from reservation join circuit on reservation.circuit = circuit.id_circuit where year(date_reservation)=?;";
            PreparedStatement ps = conn.prepareStatement(requete);
            ps.setInt(1, annee);
            ResultSet rs = ps.executeQuery();
            rs.next();
            moyenne_payee = rs.getFloat(1);
            periode = "Pendant l'année " + annee;

        } else {
            String requete = "select sum(prix_personne)/(select count(*) from personne) from reservation join circuit on reservation.circuit = circuit.id_circuit where year(date_reservation)=? and month(date_reservation)=?;";
            PreparedStatement ps = conn.prepareStatement(requete);
            ps.setInt(1, annee);
            ps.setInt(2, mois);
            ResultSet rs = ps.executeQuery();
            rs.next();
            moyenne_payee = rs.getFloat(1);
            periode = "Pendant le mois " + mois + "/" + annee;
        }

        resultat.append(periode).append(":\n\n");
        resultat.append("La moyenne dépensée par un client est: ").append(String.format("%.2f €", moyenne_payee));

        return resultat;
    }

    /**
     Permet de calculer le nombre moyen de circuits réservés sur une période donnée
     * si le mois et l'année choisis sont à 0 alors c'est depuis la création de l'application, si seul el
     * mois vaut 0 alors on regarde sur une année entière
     * @param resultat pour stocker le résultat de la requête
     * @param parent fenêtre d'affichage Swing
     * @param conn connexion à la base de données
     * @return résultat de la requête sous la forme d'une phrase
     * @throws SQLException génère une exception en cas d'erreur avec la base de données
     */
    public static StringBuilder nombre_circuit_client(StringBuilder resultat,JFrame parent , Connection conn) throws SQLException{
        int mois = moisGUI(parent);
        if (mois == -1) return null;

        int annee = anneeGUI(parent, mois);
        if (annee == -1) return null;

        float moyenne_circuits = 0;
        String periode = "";

        if (mois == 0 && annee == 0) {
            String requete = "select avg(nb_circuit) as moyenne from (select count(circuit) as nb_circuit from reservation group by client) as sous_requete;";
            PreparedStatement ps = conn.prepareStatement(requete);
            ResultSet rs = ps.executeQuery();
            rs.next();
            moyenne_circuits = rs.getFloat(1);
            periode = "Depuis la création du site";

        } else if (mois == 0 && annee != 0) {
            String requete = "select avg(nb_circuit) as moyenne from (select count(circuit) as nb_circuit from reservation where year(date_reservation)=? group by client) as sous_requete;";
            PreparedStatement ps = conn.prepareStatement(requete);
            ps.setInt(1, annee);
            ResultSet rs = ps.executeQuery();
            rs.next();
            moyenne_circuits = rs.getFloat(1);
            periode = "Pendant l'année " + annee;

        } else {
            String requete = "select avg(nb_circuit) as moyenne from (select count(circuit) as nb_circuit from reservation where month(date_reservation)=? and year(date_reservation)=? group by client) as sous_requete;";
            PreparedStatement ps = conn.prepareStatement(requete);
            ps.setInt(1, mois);
            ps.setInt(2, annee);
            ResultSet rs = ps.executeQuery();
            rs.next();
            moyenne_circuits = rs.getFloat(1);
            periode = "Pendant le mois " + mois + "/" + annee;
        }

        resultat.append(periode).append(":\n\n");
        resultat.append("En moyenne, une personne commande ").append(String.format("%.2f", moyenne_circuits)).append(" circuits");

        return resultat;

    }

    /**
     Permet de connaitre combien de circuit ont été réservés et quand sur un mois donné
     * @param resultat pour stocker le résultat de la requête
     * @param parent fenêtre d'affichage Swing
     * @param conn connexion à la base de données
     * @return résultat de la requête sous la forme d'une phrase
     * @throws SQLException génère une exception en cas d'erreur avec la base de données
     */
    public static StringBuilder repartition_vente_un_mois(StringBuilder resultat,JFrame parent , Connection conn) throws SQLException{
        int mois = moisGUI(parent);
        while (mois == 0 || mois == -1) {
            JOptionPane.showMessageDialog(parent, "Vous devez sélectionner un mois précis (pas 0)", "Erreur", JOptionPane.ERROR_MESSAGE);
            mois = moisGUI(parent);
        }
        if (mois == -1) return null;

        int annee = anneeGUI(parent, mois);
        while (annee == 0 || annee == -1) {
            JOptionPane.showMessageDialog(parent, "Vous devez sélectionner une année précise (pas 0)", "Erreur", JOptionPane.ERROR_MESSAGE);
            annee = anneeGUI(parent, mois);
        }
        if (annee == -1) return null;

        String annee_str = Integer.toString(annee);
        String mois_str = String.format("%02d", mois);
        String date_debut = annee_str + '-' + mois_str + "-01";
        String date_fin = "";

        if (mois == 1 || mois == 3 || mois == 5 || mois == 7 || mois == 8 || mois == 10 || mois == 12) {
            date_fin = annee_str + '-' + mois_str + "-31";
        } else if (mois == 2) {
            date_fin = annee_str + '-' + mois_str + "-28";
        } else {
            date_fin = annee_str + '-' + mois_str + "-30";
        }

        String requete = "SELECT date_reservation, id_circuit FROM reservation JOIN circuit ON reservation.circuit = circuit.id_circuit WHERE date_reservation BETWEEN ? AND ? order BY date_reservation;";
        PreparedStatement ps = conn.prepareStatement(requete);
        ps.setString(1, date_debut);
        ps.setString(2, date_fin);
        ResultSet rs = ps.executeQuery();

        resultat.append("Répartition des ventes en ").append(mois).append("/").append(annee).append(":\n\n");

        boolean hasData = false;
        while (rs.next()) {
            hasData = true;
            java.sql.Date date_reservation = rs.getDate("date_reservation");
            int id_circuit = rs.getInt("id_circuit");
            resultat.append(date_reservation).append(" : réservation sur le circuit numéro ").append(id_circuit).append("\n");
        }

        if (!hasData) {
            resultat.append("Aucune réservation pour cette période.");
        }
        return resultat;
    }

    /**
     Permet de demander à l'utilisateur les statistiques qu'il souhaite voir et d'afficher le résultat
     * @param parent fenêtre d'affichage Swing
     * @param conn connexion à la base de données
     * @return résultat de la requête sous la forme d'une phrase
     */
    public static String calculer_stats_utilisateurGUI(JFrame parent, Connection conn) {
        StringBuilder resultat = new StringBuilder();

        try {

            // menu de sélection des stats
            String[] options = {
                "1. Réservations payées sur une période",
                "2. Réservations non payées en cours",
                "3. Dépense moyenne par client",
                "4. Nombre moyen de circuits par client",
                "5. Répartition des ventes sur un mois"
            };

            int choix = JOptionPane.showOptionDialog(parent,
                    "Quelles informations voulez-vous avoir?",
                    "Statistiques",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choix == -1) return null; // Annulation

            choix++;//parce que choix entre 0 et 4 sinon avec le JOptionPane

            if (choix == 1) {
                // réservations payées
                resultat=reservations_payees(resultat,parent,conn);

            } else if (choix == 2) {
                // réservations non payées en cours
                resultat = resa_pas_payees_en_cours(resultat,conn);
            } else if (choix == 3) {
                // dépense moyenne par client
                resultat = depense_moyenne(resultat,parent,conn);

            } else if (choix == 4) {
                // nombre moyen de circuits par client
                resultat = nombre_circuit_client(resultat, parent, conn);
            } else if (choix == 5) {
                // répartition des ventes sur un mois
                resultat = repartition_vente_un_mois(resultat,parent,conn);
            }

        } catch (SQLException e) {
            resultat.append("Erreur lors de la récupération des statistiques:\n").append(e.getMessage());
        }

        return resultat.toString();
    }


}
