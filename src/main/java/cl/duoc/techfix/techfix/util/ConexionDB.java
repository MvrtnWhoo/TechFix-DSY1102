package cl.duoc.techfix.techfix.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Autor: Martín Jaña
// Clase para conectar el sistema TechFix con MySQL
public class ConexionDB {


    private static final String URL = "jdbc:mysql://127.0.0.1:3306/techfix_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Método para abrir la conexión con la base de datos
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Main de prueba para revisar si conecta bien antes de abrir la interfaz
    public static void main(String[] args) {
        try (Connection con = conectar()) {
            System.out.println("Conectado a techfix_db sin problemas");
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }
}