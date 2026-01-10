# Mini projet GL

## Prérequis

- Java : **GraalVM JDK 24.0.2**
- MySQL : **8.0.22-44**
- MySQL Workbench

---

## Base de données

### Lancer MySQL

Dans un terminal :

```bash
mysql -u root -p
```

---

### Création de la base, de l’utilisateur et des droits

Dans MySQL :

```sql
SOURCE install_db.sql;
```

Ce script :
- choisir la bdd
- crée l’utilisateur MySQL utilisé par l’application Java
- attribue les droits nécessaires

---

### Forward Engineering (MySQL Workbench)

Dans **MySQL Workbench** :

1. Ouvrir le squelette de la base de données (dans le dossier database)
2. Lancer le **Forward Engineering**
3. Cela crée :
    - les tables
    - les `INSERT`
    - les scripts de tests à la fin
    - les procédures et triggers


---

## Identifiants de la base de données

- **Utilisateur** : `yuumi_top`
- **Mot de passe** : `yuumi_top`
- **Base** : `2526_INFO2_ROUCHOUZE_BIHET`

Le mot de passe est volontairement identique au nom d’utilisateur

---

## Configuration Java

### Paramètres importants de la BDD

- Host
- Port
- Utilisateur
- Mot de passe

Si MySQL n’utilise pas le port `3306`, il faut le modifier dans `GestionBDD.java` (qui est dans src/main/java/gestionnaire)

---

## Exécutable

## Créer l'exécutable

Dans IntelliJ :
 - File/Project Structure/artifacts
 - Créer un artéfact JAR du projet avec le module et les dépendances
 - Build/Build artifact
 - Choisir l'artéfact voulu pour obtenir l'exécutable
 - Il se crée dans out/artefacts/...

## Lancer l'exécutable

### Avec GraalVM (marche sous Linux à l'ENSSAT et sur machines personnelles sous Windows)

```powershell
& "C:\Users\[user]\.jdks\graalvm-jdk-24.0.2\bin\java.exe" -jar ".\out\artifacts\Mini_projet_GL_jar\Mini_projet_GL.jar"
```

---

### Avec une autre version de Java (risque de ne pas marcher, good luck)

```powershell
java -jar ".\out\artifacts\Mini_projet_GL_jar\Mini_projet_GL.jar"
```