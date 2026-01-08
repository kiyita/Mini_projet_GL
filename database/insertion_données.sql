-- SCRIPT INDIQUANT LES DONNÉES À INTÉGRER À LA BASE POUR LE PEUPLEMENT INITIAL

USE `ROUCHOUZE_BIHET_PROJET_GL`;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE DeplacementJournalier;
TRUNCATE TABLE Reservation;
TRUNCATE TABLE Ville;
TRUNCATE TABLE Hotel;
TRUNCATE TABLE Circuit;
TRUNCATE TABLE Personne;

SET FOREIGN_KEY_CHECKS = 1;

-- ================================================
-- TABLE Hotel
-- ================================================

INSERT INTO Hotel Values ("Paris","Grand Hotel",5);
INSERT INTO Hotel Values ("Lyon","Hotelyon",4);
INSERT INTO Hotel Values ("Tokyo","Hotelu",5);
INSERT INTO Hotel Values ("Kyoto","Hotelu2",2);
INSERT INTO Hotel Values ("La Crau","Les vignes",0);
INSERT INTO Hotel Values ("Orléans","Rue des entrailles",1);
INSERT INTO Hotel Values ("Berlin","Hotelya",2);
INSERT INTO Hotel Values ("Madrid","Hotelo",3);

-- ================================================
-- TABLE Ville
-- ================================================

INSERT INTO Ville Values ("Paris","France","Paris");
INSERT INTO Ville Values ("Lyon","France","Lyon");
INSERT INTO Ville Values ("Tokyo","Japon","Tokyo");
INSERT INTO Ville Values ("Kyoto","Japon","Kyoto");
INSERT INTO Ville Values ("La Crau","France","La Crau");
INSERT INTO Ville Values ("Orléans","France","Orléans");
INSERT INTO Ville Values ("Berlin","Allemagne","Berlin");
INSERT INTO Ville Values ("Madrid","Espagne","Madrid");

-- ================================================
-- TABLE Personne
-- ================================================

INSERT INTO Personne (id_personne, nom, prenom, adresse, telephone, mot_de_passe) VALUES
('c1', 'Geffroy', 'Ethan', 'Lannion', 1234567890, 'wnz'),
('c2', 'Martin-Lefèvre', 'Alexandre', 'Ozgur Kebab', 0633333333, 'wnz'),
('c3', 'André', 'Célian', 'Carrefour City', 0987654321, 'wnz'),
('c4', 'Jourdin', 'Clem', 'Rue des Entrailles', 28032004, 'wnz'),
('c5', 'Blamart', 'Arthur', 'La Chiche', 42, 'wnz'),
('a6', 'Bihet', 'Lucie', 'Stanco', 21012004, 'wnz'),
('a7', 'Rouchouze', 'Alexandre', 'Alpaga', 02032004, 'wnz');

-- ================================================
-- TABLE Circuit
-- ================================================

INSERT INTO Circuit (ville_depart, ville_arrivee, nb_place, date_depart, date_arrivee, prix_personne) VALUES
('Paris', 'Madrid', 20, '2026-10-01', '2026-10-03', 300),
('Tokyo', 'Kyoto', 30, '2026-11-01', '2026-11-01', 200),
('Berlin', 'Orléans', 20, '2026-08-01', '2026-08-02', 150),
('La Crau', 'Lyon', 100, '2026-05-30', '2026-06-02', 500),
('Paris', 'Lyon', 10, '2026-02-01', '2026-02-01', 50);

-- ================================================
-- TABLE DeplacementJournalier
-- ================================================

INSERT INTO DeplacementJournalier (num_journee, heure_depart, ville_depart, heure_arrivee, ville_arrivee, Circuit_id_circuit) VALUES
(1, '2026-10-01 08:00:00', 'Paris', '2026-10-01 18:00:00', 'Orléans', 1),
(2, '2026-10-02 09:00:00', 'Orléans','2026-10-02 17:00:00', 'Lyon',  1),
(3, '2026-10-03 08:00:00', 'Lyon', '2026-10-03 19:00:00', 'Madrid', 1),

(1, '2026-11-01 10:00:00', 'Tokyo', '2026-11-01 14:00:00', 'Kyoto', 2),

(1, '2026-08-01 08:00:00', 'Berlin', '2026-08-01 18:00:00', 'Paris', 3),
(2, '2026-08-02 09:00:00', 'Paris', '2026-08-02 13:00:00', 'Orléans', 3),

(1, '2026-05-30 08:00:00', 'La Crau', '2026-05-30 14:00:00', 'Paris', 4),
(2, '2026-05-31 09:00:00', 'Paris', '2026-05-31 15:00:00', 'Orléans', 4),
(3, '2026-06-01 09:00:00', 'Orléans', '2026-06-01 15:00:00', 'Lyon', 4),
(4, '2026-06-02 10:00:00', 'Lyon', '2026-06-02 12:00:00', 'Lyon', 4),

(1, '2026-02-01 09:00:00', 'Paris', '2026-02-01 13:00:00', 'Lyon', 5);


-- ================================================
-- TABLE Reservation
-- ================================================

INSERT INTO Reservation (statut, circuit, client, nb_places_reservees, date_reservation, montant_restant) VALUES
(1, 1, 'c1', 2, '2026-09-01', 0),
(0, 1, 'c2', 1, '2026-09-05', 270),

(1, 2, 'c3', 3, '2026-10-15', 0),

(0, 3, 'c4', 2, '2026-07-10', 270),

(1, 4, 'c5', 4, '2026-04-15', 0),
(0, 4, 'c1', 2, '2026-04-20', 900),

(1, 5, 'c2', 1, '2026-01-10', 0),
(0, 5, 'c3', 2, '2026-01-15', 90);