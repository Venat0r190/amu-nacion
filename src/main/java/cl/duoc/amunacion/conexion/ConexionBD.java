package cl.duoc.amunacion.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// encargada de abrir y cerrar la conexión con MySQL
public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/amunacion?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection conexion) {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }
}