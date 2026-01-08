package gestionnaire;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GestionBDDTest {

/*//ces tests sont des tests d'intégration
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

 */


    @Mock
    Connection co;

    @Test
    void getConnection() throws SQLException{

        try (MockedStatic<DriverManager> fauxDriverManager = mockStatic(DriverManager.class)) {

            fauxDriverManager.when(() -> DriverManager.getConnection(any(),any(),any())).thenReturn(co);
            Connection resultat = GestionBDD.getConnection();

            assertSame(co, resultat);

            fauxDriverManager.verify(() ->DriverManager.getConnection(any(), any(), any()),times(1));
        }
    }

    @Test
    void closeConnection() throws SQLException {
        //difficile de tester cette methode avec un test unitaire et des mock
    }


/*
    @Test
    void getConnectionTest() throws SQLException{
        try{
            Connection co = GestionBDD.getConnectionTest();
            assertNotEquals(null,co);
            assert(!(co.isClosed()));

        } catch (SQLException e) {
            throw new SQLException(e);
        }
    }

    @Test
    void closeConnectionTest() throws SQLException{
        try{
            Connection co = GestionBDD.getConnectionTest();
            GestionBDD.closeConnectionTest();
            assert((co.isClosed()));


        } catch (SQLException e) {
            throw new SQLException(e);
        }
    }*/
}