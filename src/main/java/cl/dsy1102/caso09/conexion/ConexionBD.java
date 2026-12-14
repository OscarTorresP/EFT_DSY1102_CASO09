package cl.dsy1102.caso09.conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/XE";
    private static final String USUARIO = "otorres";
    private static final String CLAVE = "Clave123";

    private ConexionBD() {
    }
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
