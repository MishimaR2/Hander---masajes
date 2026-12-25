package com.example.hander.Dao;

import com.example.hander.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
    void actualizar(Cliente cliente) throws PersistenciaException;
}

