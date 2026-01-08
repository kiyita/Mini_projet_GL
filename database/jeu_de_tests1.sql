-- SCRIPT LISTANT LES JEUX DE TESTS (PARTIE 1),  LES RÉSULTATS ATTENDUS, ET LEUR JUSTIFICATION
-- Validation du bon fonctionnement général

USE `ROUCHOUZE_BIHET_PROJET_GL`;

-- Utilisation des données déjà insérées par insertion_données.sql
-- Vérifier les réservations du test basique

-- Test 1 : Nombre total de réservations
-- Résultat attendu : 8 réservations
SELECT COUNT(*) as total_reservations FROM Reservation;

-- Test 2 : Montant total impayé
-- Résultat attendu : 1530 EUR (c2, c3, c4, c5 doivent de l'argent)
SELECT SUM(montant_restant) as total_impaye FROM Reservation;

-- Test 3 : Répartition par statut de paiement
-- Résultat attendu : statut 1 → 4 réservations payées, statut 0 → 4 réservations non payées
SELECT statut, COUNT(*) as nombre FROM Reservation GROUP BY statut;

-- Test 4 : Nombre de places réservées par circuit
-- Résultat attendu : circuit 1 → 3 places, circuit 2 → 3 places, circuit 3 → 2 places, circuit 4 → 6 places, circuit 5 → 3 places (total 17 places)
SELECT circuit, SUM(nb_places_reservees) as total_places FROM Reservation GROUP BY circuit;

-- Test 5 : Disponibilité des places par circuit
-- Résultat attendu :
-- Circuit 1 : 20 places - 3 réservées = 17 disponibles
-- Circuit 2 : 30 places - 3 réservées = 27 disponibles
-- Circuit 3 : 20 places - 2 réservées = 18 disponibles
-- Circuit 4 : 100 places - 6 réservées = 94 disponibles
-- Circuit 5 : 10 places - 3 réservées = 7 disponibles
SELECT c.id_circuit, c.nb_place, COALESCE(SUM(r.nb_places_reservees), 0) as reservees, 
       c.nb_place - COALESCE(SUM(r.nb_places_reservees), 0) as disponibles
FROM Circuit c LEFT JOIN Reservation r ON c.id_circuit = r.circuit GROUP BY c.id_circuit;
