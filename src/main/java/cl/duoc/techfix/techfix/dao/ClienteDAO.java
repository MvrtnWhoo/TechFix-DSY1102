package cl.duoc.techfix.techfix.dao;

import cl.duoc.techfix.techfix.model.Cliente;
import cl.duoc.techfix.techfix.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Autor: Martín Jaña
// Clase DAO para gestionar las operaciones SQL de la tabla cliente
public class ClienteDAO {

    // ==================== 1. CONSULTAS (SELECT) ====================
    // Obtiene todos los clientes ordenados alfabéticamente por nombre
    public List<Cliente> listarClientes() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente ORDER BY nombre";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente c = new Cliente();
                c.setIdCliente(rs.getInt("id_cliente"));
                c.setRut(rs.getString("rut"));
                c.setNombre(rs.getString("nombre"));
                c.setTelefono(rs.getString("telefono"));
                c.setCorreo(rs.getString("correo"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar clientes: " + e.getMessage());
        }
        return lista;
    }

    // ==================== 2. INSERCIÓN DE REGISTROS (INSERT) ====================
    // Registra un nuevo cliente en la base de datos
    public boolean agregarCliente(Cliente c) {
        String sql = "INSERT INTO cliente (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al guardar cliente: " + e.getMessage());
            return false;
        }
    }
}