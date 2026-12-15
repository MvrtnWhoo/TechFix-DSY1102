package cl.duoc.techfix.techfix.dao;

import cl.duoc.techfix.techfix.model.OrdenServicio;
import cl.duoc.techfix.techfix.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Autor: Martín Jaña
// Clase DAO con el CRUD para órdenes de servicio (incluye borrado lógico)
public class OrdenServicioDAO {

    // ==================== 1. CONSULTAS DE ÓRDENES VIGENTES (SELECT) ====================
    // Lista todas las órdenes activas (excluyendo 'No Vigente') uniendo datos de equipo y cliente
    public List<OrdenServicio> listarOrdenes() {
        List<OrdenServicio> lista = new ArrayList<>();
        String sql = "SELECT o.*, c.nombre AS nombre_cliente, " +
                "CONCAT(d.tipo, ' ', d.marca, ' ', d.modelo) AS detalle_equipo " +
                "FROM orden_servicio o " +
                "INNER JOIN dispositivo d ON o.id_dispositivo = d.id_dispositivo " +
                "INNER JOIN cliente c ON d.id_cliente = c.id_cliente " +
                "WHERE o.estado != 'No Vigente' " +
                "ORDER BY o.id_orden DESC";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                OrdenServicio o = new OrdenServicio();
                o.setIdOrden(rs.getInt("id_orden"));
                o.setFechaIngreso(rs.getString("fecha_ingreso"));
                o.setProblemaReportado(rs.getString("problema_reportado"));
                o.setDiagnostico(rs.getString("diagnostico"));
                o.setEstado(rs.getString("estado"));
                o.setCostoEstimado(rs.getInt("costo_estimado"));
                o.setIdDispositivo(rs.getInt("id_dispositivo"));
                o.setNombreCliente(rs.getString("nombre_cliente"));
                o.setDetalleDispositivo(rs.getString("detalle_equipo"));
                lista.add(o);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar órdenes vigentes: " + e.getMessage());
        }
        return lista;
    }

    // ==================== 2. CREACIÓN DE ÓRDENES (INSERT) ====================
    // Registra una nueva orden de servicio vinculada a un dispositivo
    public boolean agregarOrden(OrdenServicio o) {
        String sql = "INSERT INTO orden_servicio (problema_reportado, diagnostico, estado, costo_estimado, id_dispositivo) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, o.getProblemaReportado());
            ps.setString(2, o.getDiagnostico());
            ps.setString(3, o.getEstado());
            ps.setInt(4, o.getCostoEstimado());
            ps.setInt(5, o.getIdDispositivo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al agregar orden: " + e.getMessage());
            return false;
        }
    }

    // ==================== 3. ACTUALIZACIÓN DE ESTADO Y DIAGNÓSTICO (UPDATE) ====================
    // Modifica el diagnóstico, estado y costo estimado de una orden existente
    public boolean actualizarOrden(OrdenServicio o) {
        String sql = "UPDATE orden_servicio SET diagnostico = ?, estado = ?, costo_estimado = ? WHERE id_orden = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, o.getDiagnostico());
            ps.setString(2, o.getEstado());
            ps.setInt(3, o.getCostoEstimado());
            ps.setInt(4, o.getIdOrden());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar orden: " + e.getMessage());
            return false;
        }
    }

    // ==================== 4. BORRADO LÓGICO (UPDATE ESTADO) ====================
    // Cambia el estado a 'No Vigente' sin eliminar físicamente el registro de MySQL
    public boolean eliminarOrden(int idOrden) {
        String sql = "UPDATE orden_servicio SET estado = 'No Vigente' WHERE id_orden = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idOrden);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al cambiar estado a No Vigente: " + e.getMessage());
            return false;
        }
    }
}