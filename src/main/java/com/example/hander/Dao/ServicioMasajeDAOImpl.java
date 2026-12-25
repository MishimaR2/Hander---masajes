package com.example.hander.Dao;

import com.example.hander.basedatos.ConexionDB;
import com.example.hander.model.DatoInvalidoException;
import com.example.hander.model.ServicioMasaje;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServicioMasajeDAOImpl implements ServicioMasajeDAO {

    @Override
    public List<ServicioMasaje> listarTodos() throws PersistenciaException {
        List<ServicioMasaje> lista = new ArrayList<>();
        String sql = "SELECT id_servicio, tipo_masaje, zona, duracion_minutos, precio, es_paquete, sesiones_minimas "
                + "FROM servicios_masaje ORDER BY tipo_masaje, duracion_minutos";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearServicio(rs));
            }
        } catch (SQLException | DatoInvalidoException e) {
            throw new PersistenciaException("Error al listar servicios de masaje: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<String> listarTiposUnicos() throws PersistenciaException {
        List<String> tipos = new ArrayList<>();
        String sql = "SELECT DISTINCT tipo_masaje FROM servicios_masaje ORDER BY tipo_masaje";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tipos.add(rs.getString("tipo_masaje"));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar tipos de masaje: " + e.getMessage(), e);
        }
        return tipos;
    }

    @Override
    public List<ServicioMasaje> listarPorTipo(String tipoMasaje) throws PersistenciaException {
        List<ServicioMasaje> lista = new ArrayList<>();
        String sql = "SELECT id_servicio, tipo_masaje, zona, duracion_minutos, precio, es_paquete, sesiones_minimas "
                + "FROM servicios_masaje WHERE tipo_masaje = ? ORDER BY zona, duracion_minutos";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipoMasaje);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearServicio(rs));
                }
            }
        } catch (SQLException | DatoInvalidoException e) {
            throw new PersistenciaException("Error al filtrar servicios por tipo: " + e.getMessage(), e);
        }
        return lista;
    }

    private ServicioMasaje mapearServicio(ResultSet rs) throws SQLException, DatoInvalidoException {
        return new ServicioMasaje(
                rs.getInt("id_servicio"),
                rs.getString("tipo_masaje"),
                rs.getString("zona"),
                rs.getInt("duracion_minutos"),
                rs.getDouble("precio"),
                rs.getBoolean("es_paquete"),
                rs.getInt("sesiones_minimas")
        );
    }
}