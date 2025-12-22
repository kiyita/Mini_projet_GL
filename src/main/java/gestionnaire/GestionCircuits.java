package gestionnaire;

import model.Circuit;
import model.Main;
import model.Personne;
import model.Hotel;
import model.Ville;
import model.DeplacementJournalier;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class GestionCircuits {

    //METHODES

    @Override
    public String toString() {
        return "GestionCircuits{}";
    }

/////////////////////////////////////////////////////////////////////////////////////

public static ArrayList<Circuit> filtrage_circuitsGUI(String date_depart, String date_arrivee, String pays_depart, String ville_depart, String pays_arrivee, String ville_arrivee, int nb_personnes) {
    ArrayList<Circuit> circuits = new ArrayList<>();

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
            String ville_dep_nom = rs.getString("ville_depart_nom");
            String ville_arr_nom = rs.getString("ville_arrivee_nom");
            String pays_dep = rs.getString("pays_depart");
            String pays_arr = rs.getString("pays_arrivee");
            int nb_place = rs.getInt("nb_place");
            LocalDateTime date_dep = rs.getTimestamp("date_depart").toLocalDateTime();
            LocalDateTime date_arr = rs.getTimestamp("date_arrivee").toLocalDateTime();
            int prix_personne = rs.getInt("prix_personne");

            // Créer les objets Ville comme dans l'original
            Ville v_depart = new Ville(pays_dep, null, ville_dep_nom);
            Ville v_arrivee = new Ville(pays_arr, null, ville_arr_nom);

            // Récupérer les déplacements journaliers pour ce circuit
            ArrayList<DeplacementJournalier> deplacements = new ArrayList<>();
            String query_deplacements = "SELECT * FROM deplacementjournalier WHERE circuit_id_circuit = ?";
            PreparedStatement stmt_deplacements = conn.prepareStatement(query_deplacements);
            stmt_deplacements.setInt(1, id_circuit);
            ResultSet rs_deplacements = stmt_deplacements.executeQuery();

            while (rs_deplacements.next()) {
                int jour = rs_deplacements.getInt("num_journee");
                String ville_dep_j = rs_deplacements.getString("ville_depart");
                String ville_arr_j = rs_deplacements.getString("ville_arrivee");
                LocalDateTime heure_dep = rs_deplacements.getTimestamp("heure_depart").toLocalDateTime();
                LocalDateTime heure_arr = rs_deplacements.getTimestamp("heure_arrivee").toLocalDateTime();

                DeplacementJournalier dj = new DeplacementJournalier(jour, jour, heure_dep, heure_arr, 
                    new Ville(ville_dep_j), new Ville(ville_arr_j));
                deplacements.add(dj);
            }

            Circuit circuit = new Circuit(id_circuit, v_depart, v_arrivee, nb_place, deplacements, date_dep, date_arr, prix_personne);
            circuits.add(circuit);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return circuits;
}


/////////////////////////////////////////////////////////////////////////////////////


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

/////////////////////////////////////////////////////////////////////////////////////

    public static void affichage_circuits(ArrayList<Circuit> circuits, Personne p) {
        //méthode pour afficher et faire choisir parmis les circuits filtrés
        System.out.println("Affichage des circuits filtrés:");
        for (Circuit circuit : circuits) {
            System.out.println("Circuit " + circuit.getId_circuit() + " : " + circuit.getDate_depart() + " -> " + circuit.getDate_arrivee() +
                        " | De: " + circuit.getVille_depart().getNom() + " À: " + circuit.getVille_arrivee().getNom() +
                        " | Places: " + circuit.getNb_place() + " | Prix: " + circuit.getPrix_personne() + "€");
        }

        System.out.println("Entrez l'ID du circuit que vous souhaitez regarder plus en détail ou réserver, ou 0 pour revenir au menu principal:");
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

                        System.out.println("\n Voulez-vous réserver ce circuit ? (Y/N)");
                        Scanner scanner2 = new Scanner(System.in);
                        String reserver = "Zehahahahahaha";
                        while (!reserver.equals("Y") && !reserver.equals("y") && !reserver.equals("O") && !reserver.equals("oui") && !reserver.equals("n") && !reserver.equals("N") && !reserver.equals("non")) {
                            System.out.print("Votre choix: ");
                            if (scanner2.hasNextLine()) {
                                reserver = scanner2.nextLine();
                                if (!reserver.equals("Y") && !reserver.equals("y") && !reserver.equals("O") && !reserver.equals("oui") && !reserver.equals("n") && !reserver.equals("N") && !reserver.equals("non")) {
                                    System.out.println("Choix invalide. Vous devez répondre Y ou N ");
                                }
                            }
                        }


                        if(reserver.equals("n") || reserver.equals("N") || reserver.equals("non")){
                            //on veut juste l'afficher en detail
                            affichage_details_circuit(id_choisi);
                            break;
                        }
                        else{
                            //on veut le reserver
                            if(p==null){//on n'est pas connecté



                                System.out.println("Vous n'est pas connecté, vous ne pouvez pas reserver le circuit.\n " +
                                        "Nous vous renvoyons vers le menu principal");

                                TimeUnit.SECONDS.sleep(2);
                                Main.main(null);

                            }
                            else{
                                //on est connecte
                                GestionReservations.procedure_reservation(p,id_choisi);
                            }




                        }




                    }
                }
                if (!trouve) {
                    System.out.println("ID de circuit invalide");
                }
            } catch (NumberFormatException e) {
                System.out.println("ID de circuit invalide");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

/////////////////////////////////////////////////////////////////////////////////////

    public static void creation_circuit() {
        //méthode pour créer un circuit
        System.out.println("Création d'un nouveau circuit");
        //nombre de places
        System.out.println("Nombre de places:");
        int nb_places = Integer.parseInt(new Scanner(System.in).nextLine());
        //prix par personne
        System.out.println("Prix par personne:");
        double prix_personne = Double.parseDouble(new Scanner(System.in).nextLine());
        //date de départ du circuit
        System.out.println("Date de départ du circuit (yyyy-MM-dd):");
        String date_depart_str = new Scanner(System.in).nextLine();
        LocalDate date_actuelle = LocalDate.parse(date_depart_str);
        //nombre de journées
        System.out.println("Nombre de journées:");
        int nb_journees = Integer.parseInt(new Scanner(System.in).nextLine());
        ArrayList<DeplacementJournalier> liste_deplacements = new ArrayList<>();
        for (int i = 1; i <= nb_journees; i++) { //boucle création journées
            System.out.println("Journée " + i + ":");
            DeplacementJournalier deplacement = creation_journee(i, date_actuelle);
            liste_deplacements.add(deplacement);
            date_actuelle = date_actuelle.plusDays(1); //incrémenter la date pour le prochain déplacement
        }

        try {
            Connection conn = GestionBDD.getConnection();

            // villes départ et arrive
            String ville_depart_circuit = liste_deplacements.get(0).getVille_depart().getNom();
            String ville_arrivee_circuit = liste_deplacements.get(liste_deplacements.size() - 1).getVille_arrivee().getNom();

            // dates départ et arrivée
            LocalDateTime date_depart_circuit = liste_deplacements.get(0).getDate_depart();
            LocalDateTime date_arrivee_circuit = liste_deplacements.get(liste_deplacements.size() - 1).getDate_arrivee();

            // insertion
            String circuitQuery = "INSERT INTO circuit (ville_depart, ville_arrivee, nb_place, date_depart, date_arrivee, prix_personne) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement circuitStmt = conn.prepareStatement(circuitQuery, PreparedStatement.RETURN_GENERATED_KEYS);
            circuitStmt.setString(1, ville_depart_circuit);
            circuitStmt.setString(2, ville_arrivee_circuit);
            circuitStmt.setInt(3, nb_places);
            circuitStmt.setObject(4, date_depart_circuit);
            circuitStmt.setObject(5, date_arrivee_circuit);
            circuitStmt.setDouble(6, prix_personne);
            circuitStmt.executeUpdate();

            // récup id circuit
            ResultSet generatedKeys = circuitStmt.getGeneratedKeys();
            int id_circuit = 0;
            if (generatedKeys.next()) {
                id_circuit = generatedKeys.getInt(1);
            }

            String displaceQuery = "INSERT INTO deplacementjournalier (num_journee, heure_depart, ville_depart, heure_arrivee, ville_arrivee, circuit_id_circuit) VALUES (?, ?, ?, ?, ?, ?)";
            for (DeplacementJournalier deplacement : liste_deplacements) {
                PreparedStatement displaceStmt = conn.prepareStatement(displaceQuery);
                displaceStmt.setInt(1, deplacement.getNum_journee());
                displaceStmt.setObject(2, deplacement.getDate_depart());
                displaceStmt.setString(3, deplacement.getVille_depart().getNom());
                displaceStmt.setObject(4, deplacement.getDate_arrivee());
                displaceStmt.setString(5, deplacement.getVille_arrivee().getNom());
                displaceStmt.setInt(6, id_circuit);
                displaceStmt.executeUpdate();
            }

            System.out.println("Circuit créé avec succès (ID: " + id_circuit + ")");

        } catch (SQLException e) {
            System.out.println("Erreur lors de la création du circuit");
            e.printStackTrace();
        }
    }

/////////////////////////////////////////////////////////////////////////////////////

    public static DeplacementJournalier creation_journee(int i, LocalDate date_journee) {
        //méthode pour créer une journée dans un circuit
        //ville de départ
        System.out.println("Ville de départ:");
            String ville_depart = new Scanner(System.in).nextLine();
            Ville ville_depart_type = null;
            Ville ville_arrivee_type = null;
            // vérif si la ville existe, sinon la créer
            try {
                Connection conn = GestionBDD.getConnection();
                String checkQuery = "SELECT nom, pays, hotel_nom_ville FROM ville WHERE nom = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
                checkStmt.setString(1, ville_depart);
                ResultSet rs = checkStmt.executeQuery();

                ville_depart_type = new Ville(ville_depart);
                if (!rs.next()) {
                    System.out.println("La ville '" + ville_depart + "' n'existe pas.");
                    ville_depart_type = creation_ville();
                } else {
                    String pays_ville = rs.getString("pays");
                    String hotel_ville = rs.getString("hotel_nom_ville");
                    ville_depart_type = new Ville(pays_ville, new Hotel(hotel_ville), ville_depart);
                }
            } catch (SQLException e) {
                System.out.println("Erreur lors de la vérification de la ville");
                e.printStackTrace();
            }
            //heure de départ
            System.out.println("Heure de départ (HH:MM):");
            String heure_depart = new Scanner(System.in).nextLine();
            //ville d'arrivée
            System.out.println("Ville d'arrivée:");
            String ville_arrivee = new Scanner(System.in).nextLine();
            // vérif si ville existe, sinon créer
            try {
                Connection conn = GestionBDD.getConnection();
                String checkQuery = "SELECT nom, pays, hotel_nom_ville FROM ville WHERE nom = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
                checkStmt.setString(1, ville_arrivee);
                ResultSet rs = checkStmt.executeQuery();
                ville_arrivee_type = new Ville(ville_arrivee);
                if (!rs.next()) {
                    System.out.println("La ville '" + ville_arrivee + "' n'existe pas.");
                    ville_arrivee_type = creation_ville();
                } else {
                    String pays_ville = rs.getString("pays");
                    String hotel_ville = rs.getString("hotel_nom_ville");
                    ville_arrivee_type = new Ville(pays_ville, new Hotel(hotel_ville), ville_arrivee);
                }
            } catch (SQLException e) {
                System.out.println("Erreur lors de la vérification de la ville");
                e.printStackTrace();
            }
            //heure d'arrivée
            System.out.println("Heure d'arrivée (HH:MM):");
            String heure_arrivee = new Scanner(System.in).nextLine();

            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
            LocalTime timeDepart = LocalTime.parse(heure_depart, timeFormatter);
            LocalTime timeArrivee = LocalTime.parse(heure_arrivee, timeFormatter);
            LocalDateTime dateTimeDepart = LocalDateTime.of(date_journee, timeDepart);
            LocalDateTime dateTimeArrivee = LocalDateTime.of(date_journee, timeArrivee);
            DeplacementJournalier deplacement = new DeplacementJournalier(i, i, dateTimeDepart, dateTimeArrivee, ville_depart_type, ville_arrivee_type);
            return deplacement;

    }

/////////////////////////////////////////////////////////////////////////////////////

    public static Ville creation_ville() {
        //méthode pour créer une ville
        System.out.println("Création d'une nouvelle ville");
        Scanner scanner = new Scanner(System.in);
        System.out.println("Nom de la ville:");
        String nom_ville = scanner.nextLine();
        System.out.println("Pays:");
        String pays = scanner.nextLine();
        System.out.println("Lier un hôtel existant ou en créer un nouveau ? (e/n)");
        String choix_hotel = scanner.nextLine();
        String hotel_nom_ville;
        if (choix_hotel.equalsIgnoreCase("n")) {
            hotel_nom_ville = creation_hotel(nom_ville).getNomVille();
        } else {
            System.out.println("Liste des hôtels existants:");
            //affichage des hôtels existants (à implémenter)
            System.out.println("Entrez le nom de l'hôtel à lier:");
            hotel_nom_ville = scanner.nextLine();
        }

        try {
            Connection conn = GestionBDD.getConnection();
            String query = "INSERT INTO ville (nom, pays, hotel_nom_ville) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, nom_ville);
            stmt.setString(2, pays);
            stmt.setString(3, hotel_nom_ville);
            stmt.executeUpdate();
            System.out.println("Ville créée avec succès");
            return new Ville(pays, new Hotel(nom_ville), hotel_nom_ville);
        } catch (SQLException e) {
            System.out.println("Erreur lors de la création de la ville");
            e.printStackTrace();
            return null;
        }

    }


/////////////////////////////////////////////////////////////////////////////////////

    public static Hotel creation_hotel(String nom_ville) {
        //méthode pour créer un hôtel
        System.out.println("Création d'un nouvel hôtel");
        Scanner scanner = new Scanner(System.in);

        System.out.println("Nom de l'hôtel:");
        String nom_hotel = scanner.nextLine();

        System.out.println("Nombre d'étoiles:");
        int etoiles = Integer.parseInt(scanner.nextLine());

        try {
            Connection conn = GestionBDD.getConnection();
            String query = "INSERT INTO hotel (nom_ville, nom_hotel, nb_etoiles) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS);
            stmt.setString(1, nom_ville);
            stmt.setString(2, nom_hotel);
            stmt.setInt(3, etoiles);
            stmt.executeUpdate();
            System.out.println("Hôtel créé avec succès");
            Hotel hotel = new Hotel(nom_ville, nom_hotel, etoiles);
            return hotel;
        } catch (SQLException e) {
            System.out.println("Erreur lors de la création de l'hôtel");
            e.printStackTrace();
            return null;
        }
    }


/////////////////////////////////////////////////////////////////////////////////////

    public static void modification_circuit() {
        //méthode pour modifier un circuit
        System.out.println("Modification d'un circuit existant");
        System.out.println("Liste des circuits existants:");
        //affichage des circuits existants
        try {
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT id_circuit, ville_depart, ville_arrivee, date_depart, date_arrivee, prix_personne FROM circuit ORDER BY date_depart";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_circuit") + " | " +
                        rs.getString("ville_depart") + " -> " + rs.getString("ville_arrivee") +
                        " | Départ: " + rs.getString("date_depart") + " | Prix: " + rs.getInt("prix_personne") + "€");
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des circuits");
            e.printStackTrace();
        }
        System.out.println("Entrez l'ID du circuit à modifier:");
        String id_circuit = new Scanner(System.in).nextLine();
        try {
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT num_journee FROM deplacementjournalier WHERE circuit_id_circuit = ? ORDER BY num_journee";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Integer.parseInt(id_circuit));
            ResultSet rs = stmt.executeQuery();

            System.out.println("Journées du circuit:");
            while (rs.next()) {
                System.out.println("Journée " + rs.getInt("num_journee"));
            }
        } catch (SQLException | NumberFormatException e) {
            System.out.println("Erreur lors de la récupération des journées");
            e.printStackTrace();
        }
        //choix de la journée à modifier
        System.out.println("Entrez le numéro de la journée à modifier:");
        String num_journee = new Scanner(System.in).nextLine();
        try {
            int num_journee_int = Integer.parseInt(num_journee);
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT id_journee FROM deplacementjournalier WHERE circuit_id_circuit = ? AND num_journee = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Integer.parseInt(id_circuit));
            stmt.setInt(2, num_journee_int);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id_journee = rs.getInt("id_journee");
                LocalDate date_journee = rs.getObject("heure_depart", LocalDateTime.class).toLocalDate();
                DeplacementJournalier deplacement = creation_journee(num_journee_int, date_journee);
                String updateQuery = "UPDATE deplacementjournalier SET heure_depart = ?, ville_depart = ?, heure_arrivee = ?, ville_arrivee = ? WHERE id_journee = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setObject(1, deplacement.getDate_depart());
                updateStmt.setString(2, deplacement.getVille_depart().getNom());
                updateStmt.setObject(3, deplacement.getDate_arrivee());
                updateStmt.setString(4, deplacement.getVille_arrivee().getNom());
                updateStmt.setInt(5, id_journee);
                updateStmt.executeUpdate();
                System.out.println("Journée modifiée avec succès");
            } else {
                System.out.println("Journée non trouvée");
            }
        } catch (SQLException | NumberFormatException e) {
            System.out.println("Erreur lors de la modification de la journée");
            e.printStackTrace();
        }
    }




/////////////////////////////////////////////////////////////////////////////////////
    public static void suppression_circuit() {
        //méthode pour supprimer un circuit
        System.out.println("Suppression d'un circuit existant");
        System.out.println("Liste des circuits existants:");
        try {
            Connection conn = GestionBDD.getConnection();
            String query = "SELECT id_circuit, ville_depart, ville_arrivee, date_depart, date_arrivee, prix_personne FROM circuit ORDER BY date_depart";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_circuit") + " | " +
                        rs.getString("ville_depart") + " -> " + rs.getString("ville_arrivee") +
                        " | Départ: " + rs.getString("date_depart") + " | Prix: " + rs.getInt("prix_personne") + "€");
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des circuits");
            e.printStackTrace();
        }
        System.out.println("Entrez l'ID du circuit à supprimer:");
        String id_circuit = new Scanner(System.in).nextLine();
        try {
            Connection conn = GestionBDD.getConnection();
            String deleteQuery = "DELETE FROM circuit WHERE id_circuit = ?";
            PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery);
            deleteStmt.setInt(1, Integer.parseInt(id_circuit));
            int rowsAffected = deleteStmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Circuit supprimé avec succès");
            } else {
                System.out.println("Aucun circuit trouvé avec cet ID");
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression du circuit");
            e.printStackTrace();
        }
    }


/////////////////////////////////////////////////////////////////////////////////////

    public static void nettoyer_circuits_passes() {
        //méthode pour nettoyer les circuits passés
        try {
            Connection conn = GestionBDD.getConnection();
            String query = "DELETE FROM circuit WHERE date_depart < CURDATE()";
            PreparedStatement stmt = conn.prepareStatement(query);
            int nb_supprime = stmt.executeUpdate();
            System.out.println(nb_supprime + " circuit(s) passé(s) supprimé(s)");
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression des circuits passés");
            e.printStackTrace();
        }
    }
    

/////////////////////////////////////////////////////////////////////////////////////

public static Circuit obtenirDetailsCircuit(int id_circuit) {
    try {
        Connection conn = GestionBDD.getConnection();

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
            String ville_dep_nom = circuitRs.getString("ville_depart_nom");
            String ville_arr_nom = circuitRs.getString("ville_arrivee_nom");
            String pays_dep = circuitRs.getString("pays_depart");
            String pays_arr = circuitRs.getString("pays_arrivee");
            int nb_place = circuitRs.getInt("nb_place");
            LocalDateTime date_dep = circuitRs.getTimestamp("date_depart").toLocalDateTime();
            LocalDateTime date_arr = circuitRs.getTimestamp("date_arrivee").toLocalDateTime();
            int prix_personne = circuitRs.getInt("prix_personne");

            Ville v_depart = new Ville(pays_dep, null, ville_dep_nom);
            Ville v_arrivee = new Ville(pays_arr, null, ville_arr_nom);

            ArrayList<DeplacementJournalier> deplacements = new ArrayList<>();
            String displaceQuery = "SELECT num_journee, ville_depart, ville_arrivee, heure_depart, heure_arrivee " +
                    "FROM deplacementjournalier WHERE circuit_id_circuit = ? ORDER BY num_journee";
            
            PreparedStatement displaceStmt = conn.prepareStatement(displaceQuery);
            displaceStmt.setInt(1, id_circuit);
            ResultSet displaceRs = displaceStmt.executeQuery();
            
            while (displaceRs.next()) {
                int jour = displaceRs.getInt("num_journee");
                String ville_dep_j = displaceRs.getString("ville_depart");
                String ville_arr_j = displaceRs.getString("ville_arrivee");
                LocalDateTime heure_dep = displaceRs.getTimestamp("heure_depart").toLocalDateTime();
                LocalDateTime heure_arr = displaceRs.getTimestamp("heure_arrivee").toLocalDateTime();

                DeplacementJournalier dj = new DeplacementJournalier(jour, jour, heure_dep, heure_arr, 
                    new Ville(ville_dep_j), new Ville(ville_arr_j));
                deplacements.add(dj);
            }

            return new Circuit(id_circuit, v_depart, v_arrivee, nb_place, deplacements, date_dep, date_arr, prix_personne);
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }

    return null;
}

/////////////////////////////////////////////////////////////////////////////////////

    public static void affichage_details_circuit(Integer id_circuit) {
        //méthode pour afficher les détails d'un circuit et choix de voir les détails d'une journée
        System.out.println("Affichage des détails du circuit ID: " + id_circuit);
        try {
            Connection conn = GestionBDD.getConnection();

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


/////////////////////////////////////////////////////////////////////////////////////

    public static void affichage_detail_journalier(Integer id_journee) {
        //méthode pour afficher les détails d'une journée
        System.out.println("Affichage des détails de la journée ID: " + id_journee);
        try {
            Connection conn = GestionBDD.getConnection();

            String displaceQuery = "SELECT num_journee, heure_depart, ville_depart, heure_arrivee, ville_arrivee " +
                    "FROM deplacementjournalier WHERE id_journee = ?";
            
            PreparedStatement displaceStmt = conn.prepareStatement(displaceQuery);
            displaceStmt.setInt(1, id_journee);
            ResultSet displaceRs = displaceStmt.executeQuery();
            
            if (displaceRs.next()) {
                System.out.println("\n=== DÉTAILS DE LA JOURNÉE " + displaceRs.getInt("num_journee") + " ===");
                System.out.println("Départ: " + displaceRs.getString("heure_depart") + " de " + displaceRs.getString("ville_depart"));
                System.out.println("Arrivée: " + displaceRs.getString("heure_arrivee") + " à " + displaceRs.getString("ville_arrivee"));
                
                String hotelDepartQuery = "SELECT hotel.nom_ville, nom_hotel, nb_etoiles FROM hotel JOIN Ville ON hotel.nom_ville = Ville.hotel_nom_ville WHERE Ville.nom = ?";
                PreparedStatement hotelDepartStmt = conn.prepareStatement(hotelDepartQuery);
                hotelDepartStmt.setString(1, displaceRs.getString("ville_depart"));
                ResultSet hotelDepartRs = hotelDepartStmt.executeQuery();
                
                System.out.println("\nHôtels à " + displaceRs.getString("ville_depart") + ":");
                while (hotelDepartRs.next()) {
                    System.out.println("  - " + hotelDepartRs.getString("nom_hotel") + " (" + hotelDepartRs.getInt("nb_etoiles") + "★)");
                }
                
                String hotelArriveeQuery = "SELECT hotel.nom_ville, nom_hotel, nb_etoiles FROM hotel JOIN Ville ON hotel.nom_ville = Ville.hotel_nom_ville WHERE Ville.nom = ?";
                PreparedStatement hotelArriveeStmt = conn.prepareStatement(hotelArriveeQuery);
                hotelArriveeStmt.setString(1, displaceRs.getString("ville_arrivee"));
                ResultSet hotelArriveeRs = hotelArriveeStmt.executeQuery();
                
                System.out.println("\nHôtels à " + displaceRs.getString("ville_arrivee") + ":");
                while (hotelArriveeRs.next()) {
                    System.out.println("  - " + hotelArriveeRs.getString("nom_hotel") + " (" + hotelArriveeRs.getInt("nb_etoiles") + "★)");
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'affichage des détails de la journée");
            e.printStackTrace();
        }

    }
}