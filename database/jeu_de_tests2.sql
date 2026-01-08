-- SCRIPT LISTANT LES JEUX DE TESTS (PARTIE 2),  LES RÉSULTATS ATTENDUS, ET LEUR JUSTIFICATION
-- Tests intermédiaires : circuits en cours/passés et réservations anciennes

USE `ROUCHOUZE_BIHET_PROJET_GL`;

-- Utiliser les données déjà insérées par insertion_données.sql
-- Analyser les circuits qui ont déjà commencé ou sont très proches

-- Test 1 : Circuits passés vs futurs
-- Résultat attendu : voir les circuits commençant dans moins d'1 mois ou plus d'1 mois (1 dans moins d'un mois au 8 janvier)
SELECT id_circuit, ville_depart, ville_arrivee, date_depart, date_arrivee,
    CASE WHEN date_depart < CURDATE() + INTERVAL 1 MONTH THEN 'Commence dans moins d\'1 mois'
         ELSE 'Commence dans plus d\'1 mois' END as statut_circuit
FROM Circuit ORDER BY date_depart;

-- Test 2 : Réservations sur circuits passés/en cours
-- Résultat attendu : voir les réservations des circuits terminés
SELECT r.id_reservation, r.client, r.circuit, r.date_reservation, r.statut, r.montant_restant,
       c.date_depart, c.date_arrivee,
       CASE WHEN c.date_arrivee < CURDATE() THEN 'Passé'
            WHEN c.date_depart <= CURDATE() AND c.date_arrivee >= CURDATE() THEN 'En cours'
            ELSE 'Futur' END as statut_circuit
FROM Reservation r
JOIN Circuit c ON r.circuit = c.id_circuit
ORDER BY c.date_depart;

-- Test 3 : Analyse des impayés sur circuits dans moins d'un mois
-- Résultat attendu : montant non payé pour circuits qui commencent dans moins d'un mois
SELECT SUM(CASE WHEN c.date_depart < CURDATE() + INTERVAL 30 DAY AND r.statut = 0 THEN montant_restant ELSE 0 END) as impaye_circuits_prochains
FROM Reservation r
JOIN Circuit c ON r.circuit = c.id_circuit;

-- Test 4 : Ancienneté des réservations
-- Résultat attendu : voir les réservations par ancienneté
SELECT client, COUNT(*) as nb_reservations,
       MIN(date_reservation) as plus_ancienne,
       MAX(date_reservation) as plus_recente,
       DATEDIFF(CURDATE(), MIN(date_reservation)) as jours_depuis_ancienne
FROM Reservation
GROUP BY client
ORDER BY plus_ancienne;

-- Test 5 : Clients avec réservations multiples (2, 5, 8, 11...) et analyse de fidélité
-- Résultat attendu : identifier les clients avec un nombre de réservations = 3n+2 (ici tous les clients avec des réservations multiples, donc c1, c2, c3)
SELECT r.client, COUNT(*) as total_reservations,
    SUM(CASE WHEN r.statut = 1 THEN 1 ELSE 0 END) as reservations_payees,
    SUM(CASE WHEN r.statut = 0 THEN 1 ELSE 0 END) as reservations_impayees,
    SUM(r.montant_restant) as total_impaye,
    AVG(DATEDIFF(CURDATE(), r.date_reservation)) as anciennete_moyenne_jours
FROM Reservation r
GROUP BY r.client
HAVING (COUNT(*) - 2) % 3 = 0 AND COUNT(*) >= 2
ORDER BY total_impaye DESC;
