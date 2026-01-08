-- SCRIPT LISTANT LES JEUX DE TESTS (PARTIE 3),  LES RÉSULTATS ATTENDUS, ET LEUR JUSTIFICATION
-- Statistiques avancées et analyses globales

USE `ROUCHOUZE_BIHET_PROJET_GL`;

-- Utiliser les données déjà insérées par insertion_données.sql
-- Vérifier les 8 réservations pour analyse statistique approfondie

-- Test 1 : STATISTIQUES GLOBALES
-- Résultat attendu : 8 réservations, 17 places, 1530 EUR impayés
SELECT COUNT(*) as total_reservations, 
       SUM(nb_places_reservees) as total_places,
       SUM(CASE WHEN statut = 1 THEN nb_places_reservees ELSE 0 END) as places_payees,
       SUM(CASE WHEN statut = 0 THEN nb_places_reservees ELSE 0 END) as places_non_payees,
       SUM(montant_restant) as total_impaye
FROM Reservation;

-- Test 2 : ANALYSE PAR CLIENT
-- Résultat attendu : Voir les dépenses de chaque client (c1 et c2 et c3 avec 2 résa)
SELECT client, COUNT(*) as nb_reservations, 
       SUM(nb_places_reservees) as total_places,
       SUM(CASE WHEN statut = 1 THEN nb_places_reservees * prix_circuit ELSE 0 END) as montant_paye,
       SUM(CASE WHEN statut = 0 THEN nb_places_reservees * prix_circuit ELSE 0 END) as montant_du,
       SUM(montant_restant) as impaye_exact
FROM Reservation r 
JOIN (SELECT id_circuit, prix_personne as prix_circuit FROM Circuit) c ON r.circuit = c.id_circuit
GROUP BY client ORDER BY nb_reservations DESC;

-- Test 3 : ANALYSE PAR CIRCUIT (Taux de remplissage)
-- Résultat attendu : Voir le taux de remplissage de chaque circuit
SELECT c.id_circuit, c.ville_depart, c.ville_arrivee, 
       c.nb_place, c.prix_personne,
       COUNT(r.id_reservation) as nb_reservations,
       COALESCE(SUM(r.nb_places_reservees), 0) as places_reservees,
       ROUND(100.0 * COALESCE(SUM(r.nb_places_reservees), 0) / c.nb_place, 2) as taux_remplissage,
       c.nb_place - COALESCE(SUM(r.nb_places_reservees), 0) as places_libres
FROM Circuit c LEFT JOIN Reservation r ON c.id_circuit = r.circuit
GROUP BY c.id_circuit ORDER BY taux_remplissage DESC;

-- Test 4 : ANALYSE DES PAIEMENTS
-- Résultat attendu : 4 payées et 4 non-payées avec 1530 EUR impayés
SELECT statut, 
       COUNT(*) as nombre_reservations,
       SUM(nb_places_reservees) as total_places,
       COALESCE(SUM(montant_restant), 0) as total_impaye,
       ROUND(COALESCE(SUM(montant_restant), 0) / COUNT(*), 2) as impaye_moyen
FROM Reservation GROUP BY statut;

-- Test 5 : DÉPENSE MOYENNE PAR CLIENT
-- Résultat attendu : c5 en tête avec 2000 EUR/résa
SELECT client,
       COUNT(*) as nb_reservations,
       SUM(nb_places_reservees) as total_places,
       ROUND(SUM(nb_places_reservees) / COUNT(*), 2) as places_moyennes,
       ROUND((SELECT SUM(nb_places_reservees * prix_personne) FROM Reservation r2 
              JOIN Circuit c ON r2.circuit = c.id_circuit WHERE r2.client = r.client) / COUNT(*), 2) as depense_moyenne
FROM Reservation r GROUP BY client ORDER BY depense_moyenne DESC;

-- Test 6 : VÉRIFICATION DE LA COHÉRENCE (Pas de surboking)
-- Résultat attendu : Tous les circuits doivent afficher 'OK'
SELECT c.id_circuit, c.nb_place, 
       COALESCE(SUM(r.nb_places_reservees), 0) as places_reservees,
       CASE WHEN COALESCE(SUM(r.nb_places_reservees), 0) > c.nb_place THEN 'ALERTE : SURBOKING !' 
            ELSE 'OK' END as coherence
FROM Circuit c LEFT JOIN Reservation r ON c.id_circuit = r.circuit
GROUP BY c.id_circuit;
