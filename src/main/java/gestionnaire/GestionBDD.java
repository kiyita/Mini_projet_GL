package gestionnaire;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe permettant de gérer la connexion et la déconnexion à la base de données
 */
public class GestionBDD {
    private static final String HOST = System.getenv().getOrDefault("DB_HOST", "127.0.0.1");
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "3306");
    private static final String DB_NAME = "2526_INFO2_ROUCHOUZE_BIHET";
    private static final String DB_NAME_TEST = "rouchouze_bihet_projet_gl_test";
    private static final String USER = "yuumi_top";
    private static final String PASSWORD = "yuumi_top";
    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME +
                    "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static Connection connexion = null;

    //base de donnees speciale pour effectuer les tests
    private static final String URL_TEST =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME_TEST +
                    "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static Connection connexionTest = null;

    /**
     * Permet la création de la connexion à la base de données MySQL si elle n'existe pas déjà, renvoie
     * la connexion existante sinon
     * @return connexion à la base de données
     * @throws SQLException en cas d'échec à la connexion à la base de données
     */
    public static Connection getConnection() throws SQLException {
        if (connexion == null || connexion.isClosed()) {
            connexion = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connexion;
    }

    /**
     * Permet de fermer la connexion à la base de données
     * @throws SQLException en cas d'échec de la fermeture de la connexion à la base de données
     */
    public static void closeConnection() throws SQLException {
        if (connexion != null && !connexion.isClosed()) {
            connexion.close();
            connexion = null;
        }
    }
/*
    //base de donnees speciale pour effectuer les tests
    public static Connection getConnectionTest() throws SQLException {
        if (connexionTest == null || connexionTest.isClosed()) {
            connexionTest = DriverManager.getConnection(URL_TEST, USER, PASSWORD);
        }
        return connexionTest;
    }

    public static void closeConnectionTest() throws SQLException {
        if (connexionTest != null && !connexionTest.isClosed()) {
            connexionTest.close();
            connexionTest = null;
        }
    }*/

}
