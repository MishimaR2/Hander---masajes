package com.example.enviosrapidin.Dao;

import com.example.enviosrapidin.model.Envio;
import java.util.List;

public interface EnvioDAO {
    List<Envio> obtenerTodos() throws PersistenciaException;
    void insertar(Envio envio) throws PersistenciaException;
    void actualizar(Envio envio) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    int contarActivosPorTipo(String tipoEnvio) throws PersistenciaException;
}