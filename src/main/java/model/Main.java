package model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) {

        try (Connection conn = TestConnexion.getConnection()) {

            System.out.println("Connexion MySQL réussie !");

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT NOW() AS temps");

            if (rs.next()) {
                System.out.println("Heure serveur : " + rs.getString("temps"));
            }

        } catch (Exception e) {
            System.err.println("Erreur de connexion !");
            e.printStackTrace();
        }
    }
}
