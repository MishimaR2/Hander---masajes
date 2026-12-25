package com.example.hander.Dao;

import com.example.hander.basedatos.ConexionDB;
import com.example.hander.model.Cliente;
import com.example.hander.model.DatoInvalidoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, rut, nombre, telefono, correo, ocupacion, hijos, "
                + "enfermedades, lesiones, alergias, cirugias, implantes, farmacos, usa_lentes_contacto "
                + "FROM clientes ORDER BY nombre";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        rs.getString("ocupacion"),
                        rs.getString("hijos"),
                        rs.getString("enfermedades"),
                        rs.getString("lesiones"),
                        rs.getString("alergias"),
                        rs.getString("cirugias"),
                        rs.getString("implantes"),
                        rs.getString("farmacos"),
                        rs.getBoolean("usa_lentes_contacto")
                );
                c.setIdCliente(rs.getInt("id_cliente")); // <-- Esta línea es clave
                clientes.add(c);
            }
        } catch (SQLException | DatoInvalidoException e) {
            throw new PersistenciaException("Error al obtener clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO clientes (rut, nombre, telefono, correo, ocupacion, hijos, "
                + "enfermedades, lesiones, alergias, cirugias, implantes, farmacos, usa_lentes_contacto) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setString(5, cliente.getOcupacion());
            ps.setString(6, cliente.getHijos());
            ps.setString(7, cliente.getEnfermedades());
            ps.setString(8, cliente.getLesiones());
            ps.setString(9, cliente.getAlergias());
            ps.setString(10, cliente.getCirugias());
            ps.setString(11, cliente.getImplantes());
            ps.setString(12, cliente.getFarmacos());
            ps.setBoolean(13, cliente.isUsaLentesContacto());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM clientes WHERE rut = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, rut);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el cliente (verifica que no tenga sesiones asociadas).", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE clientes SET rut = ?, nombre = ?, telefono = ?, correo = ?, "
                + "ocupacion = ?, hijos = ?, enfermedades = ?, lesiones = ?, alergias = ?, "
                + "cirugias = ?, implantes = ?, farmacos = ?, usa_lentes_contacto = ? "
                + "WHERE id_cliente = ?";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setString(5, cliente.getOcupacion());
            ps.setString(6, cliente.getHijos());
            ps.setString(7, cliente.getEnfermedades());
            ps.setString(8, cliente.getLesiones());
            ps.setString(9, cliente.getAlergias());
            ps.setString(10, cliente.getCirugias());
            ps.setString(11, cliente.getImplantes());
            ps.setString(12, cliente.getFarmacos());
            ps.setBoolean(13, cliente.isUsaLentesContacto());
            ps.setInt(14, cliente.getIdCliente());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar cliente: " + e.getMessage(), e);
        }
    }
}

