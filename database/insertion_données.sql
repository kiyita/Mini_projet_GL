-- SCRIPT INDIQUANT LES DONNÉES À INTÉGRER À LA BASE POUR LE PEUPLEMENT INITIAL

USE `ROUCHOUZE_BIHET_PROJET_GL`;

TRUNCATE TABLE DeplacementJournalier;
TRUNCATE TABLE Reservation;
TRUNCATE TABLE Ville;
TRUNCATE TABLE Hotel;
TRUNCATE TABLE Circuit;
TRUNCATE TABLE Personne;






-- Insertion des données de Hotel et Ville
INSERT INTO Hotel Values ("Paris","Grand Hotel",5);
INSERT INTO Hotel Values ("Lyon","Hotelyon",4);
INSERT INTO Hotel Values ("Tokyo","Hotelu",5);
INSERT INTO Hotel Values ("Kyoto","Hotelu2",2);
INSERT INTO Hotel Values ("La Crau","Les vignes",0);
INSERT INTO Hotel Values ("Orléans","Rue des entrailles",1);
INSERT INTO Hotel Values ("Berlin","Hotelya",2);
INSERT INTO Hotel Values ("Madrid","Hotelo",3);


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
('c1', 'Geffroy', 'Ethan', 'Lannion', 1234567890, 'mdp'),
('c2', 'Martin-Lefèvre', 'Alexandre', 'Ozgur Kebab', 0633333333, 'mdp'),
('c3', 'André', 'Célian', 'Carrefour City', 0987654321, 'mdp'),
('c4', 'Jourdin', 'Clem', 'Rue des Entrailles', 28032004, 'mdp'),
('c5', 'Blamart', 'Arthur', 'La Chiche', 42, 'mdp'),
('a6', 'Bihet', 'Lucie', 'Stanco', 21012004, 'mdp'),
('a7', 'Rouchouze', 'Alexandre', 'Alpaga', 02032004, 'mdp');

