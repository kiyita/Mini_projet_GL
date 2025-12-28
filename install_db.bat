@echo off
echo ==== INSTALLATION BASE PROJET ====

mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS rouchouze_bihet_projet_gl CHARACTER SET utf8mb4;"

mysql -u root -p -e "CREATE USER IF NOT EXISTS 'yuumi_top'@'localhost' IDENTIFIED BY 'yuumi_top';"

mysql -u root -p -e "GRANT ALL PRIVILEGES ON projet_gl.* TO 'yuumi_top'@'localhost';"

mysql -u root -p projet_gl < database.sql

echo.
echo Installation terminee.
pause
