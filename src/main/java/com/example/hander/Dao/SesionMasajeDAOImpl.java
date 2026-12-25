package com.example.hander.Dao;

import com.example.hander.basedatos.ConexionDB;
import com.example.hander.model.Cliente;
import com.example.hander.model.DatoInvalidoException;
import com.example.hander.model.EstadoSesion;
import com.example.hander.model.ServicioMasaje;
import com.example.hander.model.SesionMasaje;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class SesionMasajeDAOImpl implements SesionMasajeDAO {

    @Override
    public void guardar(SesionMasaje sesion) throws PersistenciaException {
        String sql = "INSERT INTO sesiones (codigo, id_cliente, id_servicio, fecha_hora, cantidad_sesiones, estado, observaciones) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sesion.getCodigo());
            ps.setInt(2, sesion.getCliente().getIdCliente());
            ps.setInt(3, sesion.getServicio().getIdServicio());
            ps.setTimestamp(4, Timestamp.valueOf(sesion.getFechaHora()));
            ps.setInt(5, sesion.getCantidadSesiones());
            ps.setString(6, sesion.getEstado().name());
            ps.setString(7, sesion.getObservaciones());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la sesión: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(SesionMasaje sesion) throws PersistenciaException {
        String sql = "UPDATE sesiones SET id_cliente = ?, id_servicio = ?, fecha_hora = ?, "
                + "cantidad_sesiones = ?, estado = ?, observaciones = ? WHERE codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, sesion.getCliente().getIdCliente());
            ps.setInt(2, sesion.getServicio().getIdServicio());
            ps.setTimestamp(3, Timestamp.valueOf(sesion.getFechaHora()));
            ps.setInt(4, sesion.getCantidadSesiones());
            ps.setString(5, sesion.getEstado().name());
            ps.setString(6, sesion.getObservaciones());
            ps.setString(7, sesion.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la sesión: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM sesiones WHERE codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la sesión: " + e.getMessage(), e);
        }
    }

    @Override
    public List<SesionMasaje> listarTodas() throws PersistenciaException {
        List<SesionMasaje> lista = new ArrayList<>();
        String sql = "SELECT s.codigo, s.fecha_hora, s.cantidad_sesiones, s.estado, s.observaciones, "
                + "c.id_cliente, c.rut, c.nombre, c.telefono, "
                + "m.id_servicio, m.tipo_masaje, m.zona, m.duracion_minutos, m.precio, m.es_paquete, m.sesiones_minimas "
                + "FROM sesiones s "
                + "JOIN clientes c ON s.id_cliente = c.id_cliente "
                + "JOIN servicios_masaje m ON s.id_servicio = m.id_servicio "
                + "ORDER BY s.fecha_hora DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        "" // correo (no hace falta traerlo en la tabla de sesiones)
                );
                cliente.setIdCliente(rs.getInt("id_cliente"));
                ServicioMasaje servicio = new ServicioMasaje(
                        rs.getInt("id_servicio"),
                        rs.getString("tipo_masaje"),
                        rs.getString("zona"),
                        rs.getInt("duracion_minutos"),
                        rs.getDouble("precio"),
                        rs.getBoolean("es_paquete"),
                        rs.getInt("sesiones_minimas")
                );
                SesionMasaje sesion = new SesionMasaje(
                        rs.getString("codigo"),
                        cliente,
                        servicio,
                        rs.getTimestamp("fecha_hora").toLocalDateTime(),
                        rs.getInt("cantidad_sesiones"),
                        EstadoSesion.valueOf(rs.getString("estado")),
                        rs.getString("observaciones")
                );
                lista.add(sesion);
            }
        } catch (SQLException | DatoInvalidoException e) {
            throw new PersistenciaException("Error al listar las sesiones: " + e.getMessage(), e);
        }
        return lista;
    }
}