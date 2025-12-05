package model;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestConnexion {

    private static final String HOST = "localhost";
    private static final int PORT = 3306;
    private static final String DB_NAME = "rouchouze_bihet_projet_gl";
    private static final String USER = "yuumi_top";
    private static final String PASSWORD = "UwU";

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME +
                    "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
