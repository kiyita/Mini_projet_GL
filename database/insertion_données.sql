-- SCRIPT INDIQUANT LES DONNÉES À INTÉGRER À LA BASE POUR LE PEUPLEMENT INITIAL

USE `ROUCHOUZE_BIHET_PROJET_GL`;

TRUNCATE TABLE Personne;
TRUNCATE TABLE Hotel;
TRUNCATE TABLE Circuit;
TRUNCATE TABLE Ville;
TRUNCATE TABLE Reservation;
TRUNCATE TABLE DeplacementJournalier;

-- ================================================
-- TABLE Personne
-- ================================================

INSERT INTO Personne (id_personne, nom, prenom, adresse, telephone, mot_de_passe) VALUES
('c1', 'Geffroy', 'Ethan', 'Lannion', 1234567890, 'mdp'),
('c2', 'Martin-Lefèvre', 'Alexandre', 'Ozgur Kebab', 0633333333, 'mdp'),
('c3', 'André', 'Célian', 'Carrefour City', 0987654321, 'mdp'),
('c4', 'Jourdin', 'Clem', 'Rue des Entrailles', 28032004, 'mdp'),
('c5', 'Blamart', 'Arthur', 'La Chiche', 42, 'mdp'),
('a6', 'Bihet', 'Lucie', 'Stanco', 21012004, 'mdp'),
('a7', 'Rouchouze', 'Alexandre', 'Alpaga', 02032004, 'mdp');

