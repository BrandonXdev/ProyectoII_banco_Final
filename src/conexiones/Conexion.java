package conexiones;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL = "jdbc:mariadb://localhost:3306/sistema_bancario?sslMode=disable";
    private static final String USUARIO = "usuario_banco";
    private static final String CLAVE = "Banco2026";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
