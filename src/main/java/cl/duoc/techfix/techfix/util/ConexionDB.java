package cl.duoc.techfix.techfix.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Autor: Martín Jaña
// Clase para conectar el sistema TechFix con MySQL
public class ConexionDB {

    // Guardé la ruta de mi base de datos local
    private static final String URL = "jdbc:mysql://localhost:3306/techfix_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    // Método para abrir la conexión con la base de datos

    public static Connection conectar() throws SQLException {

        return DriverManager.getConnection(URL);
    }

    // Main de prueba para revisar si conecta bien

    public static void main(String[] args) {

        try {
            Connection con = conectar();

            System.out.println("Conectado a techfix_db sin problemas");

            con.close();

        } catch (SQLException e) {

            System.out.println("Error al conectar: " + e.getMessage());
        }
    }
}