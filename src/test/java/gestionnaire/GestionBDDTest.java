package gestionnaire;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class GestionBDDTest {

    @Test
    void getConnection() throws SQLException{
        try{
            Connection co = GestionBDD.getConnection();
            assertNotEquals(null,co);
            assert(!(co.isClosed()));

        } catch (SQLException e) {
            throw new SQLException(e);
        }
    }

    @Test
    void closeConnection() throws SQLException {
        try{
            Connection co = GestionBDD.getConnection();
            GestionBDD.closeConnection();
            assert((co.isClosed()));


        } catch (SQLException e) {
            throw new SQLException(e);
        }
    }
}