package com.example.enviosrapidin.Dao;

import com.example.enviosrapidin.basedatos.ConexionDB;
import com.example.enviosrapidin.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnvioDAOImpl implements EnvioDAO {

    @Override
    public List<Envio> obtenerTodos() throws PersistenciaException {
        List<Envio> envios = new ArrayList<>();
        String sql = "SELECT e.codigo, e.tipo_envio, e.id_cliente, e.ciudad_destino, e.costo_base, e.estado, " +
                "e.peso_kg, e.dias_estimados, e.requiere_firma, e.recargo_urgencia, " +
                "c.rut, c.nombre, c.telefono " +
                "FROM envios e INNER JOIN clientes c ON e.id_cliente = c.id_cliente " +
                "ORDER BY e.codigo";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );

                Envio envio;
                if ("NORMAL".equals(rs.getString("tipo_envio"))) {
                    envio = new EnvioNormal(
                            rs.getString("codigo"),
                            cliente,
                            rs.getString("ciudad_destino"),
                            rs.getDouble("costo_base"),
                            EstadoEnvio.valueOf(rs.getString("estado")),
                            rs.getDouble("peso_kg"),
                            rs.getInt("dias_estimados")
                    );
                } else {
                    envio = new EnvioExpress(
                            rs.getString("codigo"),
                            cliente,
                            rs.getString("ciudad_destino"),
                            rs.getDouble("costo_base"),
                            EstadoEnvio.valueOf(rs.getString("estado")),
                            rs.getBoolean("requiere_firma"),
                            rs.getDouble("recargo_urgencia")
                    );
                }
                envios.add(envio);
            }
        } catch (SQLException | DatoInvalidoException e) {
            throw new PersistenciaException("No fue posible listar los envíos desde la base de datos.", e);
        }
        return envios;
    }

    @Override
    public void insertar(Envio envio) throws PersistenciaException {
        String sql = "INSERT INTO envios " +
                "(codigo, tipo_envio, id_cliente, ciudad_destino, costo_base, estado, " +
                "peso_kg, dias_estimados, requiere_firma, recargo_urgencia) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, envio.getCodigo());
            ps.setString(2, obtenerTipoTexto(envio));
            ps.setInt(3, envio.getCliente().getIdCliente());
            ps.setString(4, envio.getCiudadDestino());
            ps.setDouble(5, envio.getCostoBase());
            ps.setString(6, envio.getEstado().name());

            if (envio instanceof EnvioNormal normal) {
                ps.setDouble(7, normal.getPesoKg());
                ps.setInt(8, normal.getDiasEstimados());
                ps.setNull(9, Types.BOOLEAN);
                ps.setNull(10, Types.DECIMAL);
            } else if (envio instanceof EnvioExpress express) {
                ps.setNull(7, Types.DECIMAL);
                ps.setNull(8, Types.INTEGER);
                ps.setBoolean(9, express.isRequiereFirma());
                ps.setDouble(10, express.getRecargoUrgencia());
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el envío en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Envio envio) throws PersistenciaException {
        String sql = "UPDATE envios SET tipo_envio = ?, id_cliente = ?, ciudad_destino = ?, " +
                "costo_base = ?, estado = ?, peso_kg = ?, dias_estimados = ?, " +
                "requiere_firma = ?, recargo_urgencia = ? " +
                "WHERE codigo = ?";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, obtenerTipoTexto(envio));
            ps.setInt(2, envio.getCliente().getIdCliente());
            ps.setString(3, envio.getCiudadDestino());
            ps.setDouble(4, envio.getCostoBase());
            ps.setString(5, envio.getEstado().name());

            if (envio instanceof EnvioNormal normal) {
                ps.setDouble(6, normal.getPesoKg());
                ps.setInt(7, normal.getDiasEstimados());
                ps.setNull(8, Types.BOOLEAN);
                ps.setNull(9, Types.DECIMAL);
            } else if (envio instanceof EnvioExpress express) {
                ps.setNull(6, Types.DECIMAL);
                ps.setNull(7, Types.INTEGER);
                ps.setBoolean(8, express.isRequiereFirma());
                ps.setDouble(9, express.getRecargoUrgencia());
            }

            ps.setString(10, envio.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el envío en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM envios WHERE codigo = ?";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el envío de la base de datos.", e);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipoEnvio) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM envios WHERE UPPER(tipo_envio) = UPPER(?) AND UPPER(estado) <> 'ENTREGADO'";
        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, tipoEnvio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar la capacidad disponible por tipo.", e);
        }
        return 0;

    }

    private String obtenerTipoTexto(Envio envio) {
        if (envio instanceof EnvioNormal) {
            return "NORMAL";
        }
        return "EXPRESS";
    }
}