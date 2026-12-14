package cl.duoc.techfix.techfix.dao;

import cl.duoc.techfix.techfix.model.Dispositivo;
import cl.duoc.techfix.techfix.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Autor: Martín Jaña

// Clase DAO para manejar los dispositivos en MySQL

public class DispositivoDAO {

    // Listo todos los equipos registrados

    public List<Dispositivo> listarDispositivos() {

        List<Dispositivo> lista = new ArrayList<>();

        String sql = "SELECT * FROM dispositivo";

        try (Connection con = ConexionDB.conectar();

             PreparedStatement ps = con.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Dispositivo d = new Dispositivo();

                d.setIdDispositivo(rs.getInt("id_dispositivo"));

                d.setTipo(rs.getString("tipo"));

                d.setMarca(rs.getString("marca"));

                d.setModelo(rs.getString("modelo"));

                d.setNumeroSerie(rs.getString("numero_serie"));

                d.setIdCliente(rs.getInt("id_cliente"));

                lista.add(d);
            }
        } catch (SQLException e) {

            System.out.println("Error al listar dispositivos: " + e.getMessage());

        }
        return lista;
    }

    // Guardo un dispositivo nuevo en la base de datos

    public boolean agregarDispositivo(Dispositivo d) {

        String sql = "INSERT INTO dispositivo (tipo, marca, modelo, numero_serie, id_cliente) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, d.getTipo());

            ps.setString(2, d.getMarca());

            ps.setString(3, d.getModelo());

            ps.setString(4, d.getNumeroSerie());

            ps.setInt(5, d.getIdCliente());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Error al guardar dispositivo: " + e.getMessage());

            return false;
        }
    }
}