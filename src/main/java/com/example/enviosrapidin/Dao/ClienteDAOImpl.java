package com.example.enviosrapidin.Dao;

import com.example.enviosrapidin.basedatos.ConexionDB;
import com.example.enviosrapidin.model.Cliente;
import com.example.enviosrapidin.model.DatoInvalidoException;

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
        String sql = "SELECT id_cliente, rut, nombre, telefono FROM clientes ORDER BY nombre";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                clientes.add(c);
            }
        } catch (SQLException | DatoInvalidoException e) {
            throw new PersistenciaException("No fue posible listar los clientes desde la base de datos.", e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO clientes (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el cliente en la base de datos.", e);
        }
    }
}

