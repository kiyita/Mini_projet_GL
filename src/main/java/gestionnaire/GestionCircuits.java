package gestionnaire;

import model.Circuit;
import model.Ville;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

public class GestionCircuits {

    //METHODES

    @Override
    public String toString() {
        return "GestionCircuits{}";
    }



    public static ArrayList<Circuit> filtrage_circuits() {
        //méthode pour filtrer les circuits selon les choix de l'utilisateur
        ArrayList<Circuit> circuits = new ArrayList<>();

        //date départ
        System.out.println("Choix de la date de départ au format yyyy-MM-dd, si vous n'avez pas de préférence, laissez vide:");
        String date_depart = new Scanner(System.in).nextLine();
        if (!date_depart.isEmpty()) {
            if (!date_depart.matches("\\d{4}-\\d{2}-\\d{2}")) {
                System.out.println("Format de date invalide. Veuillez utiliser le format yyyy-MM-dd");
                return circuits;
            }
        }
        //date arrivée
        System.out.println("Choix de la date d'arrivée au format yyyy-MM-dd, si vous n'avez pas de préférence, laissez vide:");
        String date_arrivee = new Scanner(System.in).nextLine();
        if (!date_arrivee.isEmpty()) {
            if (!date_arrivee.matches("\\d{4}-\\d{2}-\\d{2}")) {
                System.out.println("Format de date invalide. Veuillez utiliser le format yyyy-MM-dd");
                return circuits;
            }
        }
        //pays départ
        System.out.println("Choix du pays de départ, si vous n'avez pas de préférence, laissez vide:");
        String pays_depart = new Scanner(System.in).nextLine();
        //ville départ
        System.out.println("Choix de la ville de départ, si vous n'avez pas de préférence, laissez vide:");
        String ville_depart = new Scanner(System.in).nextLine();
        //pays arrivée
        System.out.println("Choix du pays d'arrivée, si vous n'avez pas de préférence, laissez vide:");
        String pays_arrivee = new Scanner(System.in).nextLine();
        //ville arrivée
        System.out.println("Choix de la ville d'arrivée, si vous n'avez pas de préférence, laissez vide:");
        String ville_arrivee = new Scanner(System.in).nextLine();
        //nombre de personnes
        System.out.println("Choix du nombre de personnes, si vous n'avez pas de préférence, laissez vide:");
        String nb_personnes_str = new Scanner(System.in).nextLine();
        int nb_personnes = 0;
        if (!nb_personnes_str.isEmpty()) {
            try {
                nb_personnes = Integer.parseInt(nb_personnes_str);
            } catch (NumberFormatException e) {
                System.out.println("Nombre de personnes invalide");
                return circuits;
            }
        }

        try {
            Connection conn = GestionBDD.getConnection();
            
            // Construire la requête dynamiquement selon les filtres
            StringBuilder query = new StringBuilder(
                "SELECT DISTINCT c.id_circuit, c.ville_depart, c.ville_arrivee, c.nb_place, " +
                "c.date_depart, c.date_arrivee, c.prix_personne, " +
                "v_depart.nom AS ville_depart_nom, v_depart.pays AS pays_depart, " +
                "v_arrivee.nom AS ville_arrivee_nom, v_arrivee.pays AS pays_arrivee " +
                "FROM circuit c " +
                "JOIN ville v_depart ON c.ville_depart = v_depart.nom " +
                "JOIN ville v_arrivee ON c.ville_arrivee = v_arrivee.nom " +
                "LEFT JOIN deplacementjournalier dj ON c.id_circuit = dj.circuit_id_circuit " +
                "WHERE 1=1"
            );

            // Ajouter les conditions de filtre
            if (!date_depart.isEmpty()) {
                query.append(" AND DATE(c.date_depart) = '").append(date_depart).append("'");
            }
            if (!date_arrivee.isEmpty()) {
                query.append(" AND DATE(c.date_arrivee) = '").append(date_arrivee).append("'");
            }
            if (!pays_depart.isEmpty()) {
                query.append(" AND v_depart.pays = '").append(pays_depart).append("'");
            }
            if (!ville_depart.isEmpty()) {
                query.append(" AND v_depart.nom = '").append(ville_depart).append("'");
            }
            if (!pays_arrivee.isEmpty()) {
                query.append(" AND v_arrivee.pays = '").append(pays_arrivee).append("'");
            }
            if (!ville_arrivee.isEmpty()) {
                query.append(" AND v_arrivee.nom = '").append(ville_arrivee).append("'");
            }
            if (nb_personnes > 0) {
                query.append(" AND c.nb_place >= ").append(nb_personnes);
            }

            PreparedStatement stmt = conn.prepareStatement(query.toString());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id_circuit = rs.getInt("id_circuit");
                String ville_dep_str = rs.getString("ville_depart");
                String ville_arr_str = rs.getString("ville_arrivee");
                int nb_place = rs.getInt("nb_place");
                String dateDepart = rs.getString("date_depart");
                String dateArrivee = rs.getString("date_arrivee");
                int prix_personne = rs.getInt("prix_personne");
                String nom_ville_depart = rs.getString("ville_depart_nom");
                String nom_ville_arrivee = rs.getString("ville_arrivee_nom");
                String pays_ville_depart = rs.getString("pays_depart");
                String pays_ville_arrivee = rs.getString("pays_arrivee");
                
                // Créer les objets Ville
                Ville ville_dep = new Ville(pays_ville_depart, null, nom_ville_depart);
                Ville ville_arr = new Ville(pays_ville_arrivee, null, nom_ville_arrivee);
                
                // Convertir les dates de String en LocalDateTime
                LocalDateTime datePartance;
                LocalDateTime dateArrive;

                if (dateDepart.contains(" ")) {
                    // Format with time: "2025-12-01 10:30:00"
                    datePartance = LocalDateTime.parse(dateDepart.replace(" ", "T"));
                } else {
                    // Format date only: "2025-12-01" - add midnight time
                    datePartance = LocalDateTime.parse(dateDepart + "T00:00:00");
                }

                if (dateArrivee.contains(" ")) {
                    // Format with time: "2025-12-01 10:30:00"
                    dateArrive = LocalDateTime.parse(dateArrivee.replace(" ", "T"));
                } else {
                    // Format date only: "2025-12-01" - add midnight time
                    dateArrive = LocalDateTime.parse(dateArrivee + "T00:00:00");
                }
                
                // Créer l'objet Circuit
                Circuit circuit = new Circuit(id_circuit, ville_dep, ville_arr, nb_place, 
                                            new ArrayList<>(), datePartance, dateArrive, prix_personne);
                circuits.add(circuit);
            }
            
            if (circuits.isEmpty()) {
                System.out.println("Aucun circuit ne correspond à vos critères");
            } else {
                System.out.println("\n" + circuits.size() + " circuit(s) trouvé(s)");
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur lors de la recherche des circuits");
            e.printStackTrace();
        }
        
        return circuits;
    }



    public static void affichage_circuits(ArrayList<Circuit> circuits) {
        //méthode pour afficher et faire choisir parmis les circuits filtrés
        System.out.println("Affichage des circuits filtrés:");
        for (Circuit circuit : circuits) {
            System.out.println("Circuit " + circuit.getId_circuit() + " : " + circuit.getDate_depart() + " -> " + circuit.getDate_arrivee() +
                        " | De: " + circuit.getVille_depart().getNom() + " À: " + circuit.getVille_arrivee().getNom() +
                        " | Places: " + circuit.getNb_place() + " | Prix: " + circuit.getPrix_personne() + "€");
        }

        System.out.println("Entrez l'ID du circuit que vous souhaitez choisir, ou 0 pour revenir au menu principal:");
        String choix_circuit = new Scanner(System.in).nextLine();
        if (choix_circuit.equals("0")) {
            return;
        }
        else {
            try {
                Integer id_choisi = Integer.parseInt(choix_circuit);
                boolean trouve = false;
                for (Circuit circuit : circuits) {
                    if (circuit.getId_circuit() == id_choisi) {
                        trouve = true;
                        affichage_details_circuit(id_choisi);
                        break;
                    }
                }
                if (!trouve) {
                    System.out.println("ID de circuit invalide");
                }
            } catch (NumberFormatException e) {
                System.out.println("ID de circuit invalide");
            }
        }
    }



    public static void creation_circuit() {
        //méthode pour créer un circuit
        System.out.println("Création d'un nouveau circuit");
        //nombre de places
        System.out.println("Nombre de places:");
        int nb_places = Integer.parseInt(new Scanner(System.in).nextLine());
        //prix par personne
        System.out.println("Prix par personne:");
        double prix_personne = Double.parseDouble(new Scanner(System.in).nextLine());
    }

    public static void creation_ville() {
        //méthode pour créer une ville
        System.out.println("Création d'une nouvelle ville");
        Scanner scanner = new Scanner(System.in);
        System.out.println("Nom de la ville:");
        String nom_ville = scanner.nextLine();
        System.out.println("Pays:");
        String pays = scanner.nextLine();
        System.out.println("Lier un hôtel existant ou en créer un nouveau ? (e/n)");
        String choix_hotel = scanner.nextLine();
        String nom_hotel;
        if (choix_hotel.equalsIgnoreCase("n")) {
            nom_hotel = creation_hotel();
        } else {
            System.out.println("Liste des hôtels existants:");
            //affichage des hôtels existants (à implémenter)
            System.out.println("Entrez le nom de l'hôtel à lier:");
            nom_hotel = scanner.nextLine();
        }

        try {//pas fonctionnel encore, à finir
            Connection conn = GestionBDD.getConnection();
            String query = "INSERT INTO ville (nom, pays, hotel) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, nom_ville);
            stmt.setString(2, pays);
            stmt.setString(3, nom_hotel); //à décommenter si on lie un hôtel existant
            stmt.executeUpdate();
            System.out.println("Ville créée avec succès");
        } catch (SQLException e) {
            System.out.println("Erreur lors de la création de la ville");
            e.printStackTrace();
        }

    }

    public static String creation_hotel() {
        //méthode pour créer un hôtel
        System.out.println("Création d'un nouvel hôtel");
        Scanner scanner = new Scanner(System.in);

        System.out.println("Nom de l'hôtel:");
        String nom = scanner.nextLine();

        System.out.println("Adresse:");
        String adresse = scanner.nextLine();

        System.out.println("Nombre d'étoiles:");
        int etoiles = Integer.parseInt(scanner.nextLine());

        try {
            Connection conn = GestionBDD.getConnection();
            String query = "INSERT INTO hotel (nom, ville, nb_etoiles) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, nom);
            stmt.setString(2, adresse);
            stmt.setInt(3, etoiles);
            stmt.executeUpdate();
            System.out.println("Hôtel créé avec succès");
            return nom;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la création de l'hôtel");
            e.printStackTrace();
            return null;
        }
    }

    public static void modification_circuit() {
        //méthode pour modifier un circuit
        System.out.println("Modification d'un circuit existant");
        System.out.println("Liste des circuits existants:");
        //affichage des circuits existants (à implémenter)
        System.out.println("Entrez l'ID du circuit à modifier:");
        String id_circuit = new Scanner(System.in).nextLine();
    }

    public static void suppression_circuit() {
        //méthode pour supprimer un circuit
        System.out.println("Suppression d'un circuit existant");
        System.out.println("Liste des circuits existants:");
        //affichage des circuits existants (à implémenter)
        System.out.println("Entrez l'ID du circuit à supprimer:");
        String id_circuit = new Scanner(System.in).nextLine();
    }

    public static void modification_journee() {
        //méthode pour modifier une journée d'un circuit
    }

    public static void nettoyer_circuits_passes() {
        //méthode pour nettoyer les circuits passés
    }
    

    public static void affichage_details_circuit(Integer id_circuit) {
        //méthode pour afficher les détails d'un circuit et choix de voir les détails d'une journée
        System.out.println("Affichage des détails du circuit ID: " + id_circuit);
        try {
            Connection conn = GestionBDD.getConnection();
            
            // Fetch circuit details
            String circuitQuery = "SELECT c.id_circuit, c.ville_depart, c.ville_arrivee, c.nb_place, " +
                    "c.date_depart, c.date_arrivee, c.prix_personne, " +
                    "v_depart.nom AS ville_depart_nom, v_depart.pays AS pays_depart, " +
                    "v_arrivee.nom AS ville_arrivee_nom, v_arrivee.pays AS pays_arrivee " +
                    "FROM circuit c " +
                    "JOIN ville v_depart ON c.ville_depart = v_depart.nom " +
                    "JOIN ville v_arrivee ON c.ville_arrivee = v_arrivee.nom " +
                    "WHERE c.id_circuit = ?";
            
            PreparedStatement circuitStmt = conn.prepareStatement(circuitQuery);
            circuitStmt.setInt(1, id_circuit);
            ResultSet circuitRs = circuitStmt.executeQuery();
            
            if (circuitRs.next()) {
                System.out.println("\n=== DÉTAILS DU CIRCUIT " + id_circuit + " ===");
                System.out.println("Départ: " + circuitRs.getString("ville_depart_nom") + ", " + circuitRs.getString("pays_depart"));
                System.out.println("Arrivée: " + circuitRs.getString("ville_arrivee_nom") + ", " + circuitRs.getString("pays_arrivee"));
                System.out.println("Date départ: " + circuitRs.getString("date_depart"));
                System.out.println("Date arrivée: " + circuitRs.getString("date_arrivee"));
                System.out.println("Places disponibles: " + circuitRs.getInt("nb_place"));
                System.out.println("Prix par personne: " + circuitRs.getInt("prix_personne") + "€");
                
                // Fetch daily displacements
                String displaceQuery = "SELECT num_journee, ville_depart, ville_arrivee " +
                        "FROM deplacementjournalier WHERE circuit_id_circuit = ? ORDER BY num_journee";
                
                PreparedStatement displaceStmt = conn.prepareStatement(displaceQuery);
                displaceStmt.setInt(1, id_circuit);
                ResultSet displaceRs = displaceStmt.executeQuery();
                
                System.out.println("\n=== DÉPLACEMENTS JOURNALIERS ===");
                while (displaceRs.next()) {
                    System.out.println("Jour " + displaceRs.getInt("num_journee") + ": " + 
                            displaceRs.getString("ville_depart") + " -> " + displaceRs.getString("ville_arrivee"));
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'affichage des détails");
            e.printStackTrace();
        }
        System.out.println("\nEntrez le numéro de la journée à consulter en détail, ou 0 pour revenir:");
        String choix_journee = new Scanner(System.in).nextLine();
        if (!choix_journee.equals("0")) {
            try {
            int num_journee = Integer.parseInt(choix_journee);
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT id_journee FROM deplacementjournalier WHERE circuit_id_circuit = ? AND num_journee = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id_circuit);
            stmt.setInt(2, num_journee);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id_journee = rs.getInt("id_journee");
                affichage_detail_journalier(id_journee);
            } else {
                System.out.println("Journée non trouvée");
            }
            } catch (NumberFormatException | SQLException e) {
            System.out.println("Erreur lors de la sélection de la journée");
            }
        }
    }

    public static void affichage_detail_journalier(Integer id_journee) {
        //méthode pour afficher les détails d'une journée
        System.out.println("Affichage des détails de la journée ID: " + id_journee);
        try {
            Connection conn = GestionBDD.getConnection();
            
            // Fetch daily displacement details
            String displaceQuery = "SELECT num_journee, heure_depart, ville_depart, heure_arrivee, ville_arrivee " +
                    "FROM deplacementjournalier WHERE id_journee = ?";
            
            PreparedStatement displaceStmt = conn.prepareStatement(displaceQuery);
            displaceStmt.setInt(1, id_journee);
            ResultSet displaceRs = displaceStmt.executeQuery();
            
            if (displaceRs.next()) {
                System.out.println("\n=== DÉTAILS DE LA JOURNÉE " + displaceRs.getInt("num_journee") + " ===");
                System.out.println("Départ: " + displaceRs.getString("heure_depart") + " de " + displaceRs.getString("ville_depart"));
                System.out.println("Arrivée: " + displaceRs.getString("heure_arrivee") + " à " + displaceRs.getString("ville_arrivee"));
                
                // Fetch hotels for departure city
                String hotelDepartQuery = "SELECT hotel.nom, adresse, nb_etoiles FROM hotel JOIN Ville ON hotel.nom = Ville.hotel_nom WHERE Ville.nom = ?";
                PreparedStatement hotelDepartStmt = conn.prepareStatement(hotelDepartQuery);
                hotelDepartStmt.setString(1, displaceRs.getString("ville_depart"));
                ResultSet hotelDepartRs = hotelDepartStmt.executeQuery();
                
                System.out.println("\nHôtels à " + displaceRs.getString("ville_depart") + ":");
                while (hotelDepartRs.next()) {
                    System.out.println("  - " + hotelDepartRs.getString("nom") + " (" + hotelDepartRs.getInt("nb_etoiles") + "★)");
                }
                
                // Fetch hotels for arrival city
                String hotelArriveeQuery = "SELECT hotel.nom, adresse, nb_etoiles FROM hotel JOIN Ville ON hotel.nom = Ville.hotel_nom WHERE Ville.nom = ?";
                PreparedStatement hotelArriveeStmt = conn.prepareStatement(hotelArriveeQuery);
                hotelArriveeStmt.setString(1, displaceRs.getString("ville_arrivee"));
                ResultSet hotelArriveeRs = hotelArriveeStmt.executeQuery();
                
                System.out.println("\nHôtels à " + displaceRs.getString("ville_arrivee") + ":");
                while (hotelArriveeRs.next()) {
                    System.out.println("  - " + hotelArriveeRs.getString("nom") + " (" + hotelArriveeRs.getInt("nb_etoiles") + "★)");
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'affichage des détails de la journée");
            e.printStackTrace();
        }

    }
}