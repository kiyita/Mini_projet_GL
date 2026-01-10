-- =========================================
-- Création utilisateur MySQL + droits
-- Projet : Mini_projet_GL
-- =========================================

-- Création de la base si elle n'existe pas
CREATE DATABASE IF NOT EXISTS 2526_INFO2_ROUCHOUZE_BIHET
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

-- Suppression propre de l'utilisateur (évite les conflits)
DROP USER IF EXISTS 'yuumi_top'@'localhost';
DROP USER IF EXISTS 'yuumi_top'@'%';

-- Création de l'utilisateur (compatible Java / JDBC)
CREATE USER 'yuumi_top'@'localhost'
IDENTIFIED WITH mysql_native_password
BY 'yuumi_top';

CREATE USER 'yuumi_top'@'%'
IDENTIFIED WITH mysql_native_password
BY 'yuumi_top';

-- Attribution des droits sur la base
GRANT ALL PRIVILEGES
ON 2526_INFO2_ROUCHOUZE_BIHET.*
TO 'yuumi_top'@'localhost';

GRANT ALL PRIVILEGES
ON 2526_INFO2_ROUCHOUZE_BIHET.*
TO 'yuumi_top'@'%';

-- Application des changements
FLUSH PRIVILEGES;

-- Message de contrôle
SELECT 'Utilisateur yuumi_top créé et droits appliqués' AS STATUS;

