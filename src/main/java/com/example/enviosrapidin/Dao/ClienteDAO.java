package com.example.enviosrapidin.Dao;

import com.example.enviosrapidin.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
}