package org.example.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = System.getenv().getOrDefault("FOGON_DB_URL", "jdbc:mysql://localhost:3306/fogon_austral");
    private static final String USUARIO = System.getenv().getOrDefault("FOGON_DB_USER", "root");
    private static final String CLAVE = System.getenv().getOrDefault("FOGON_DB_PASSWORD", "");

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrarConexion(Connection conexion) throws SQLException {
        if (conexion != null) {
            conexion.close();
        }
    }
}
